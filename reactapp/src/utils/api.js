// Dynamic API base URL that works in different environments
const getApiBase = () => {
  if (process.env.NODE_ENV === 'development') {
    return 'http://localhost:8080';
  }
  // Use relative path for production
  return '';
};

const API_BASE = `${getApiBase()}/api/polls`; 

export async function createPoll(poll) {
  console.log("API Request Payload:", poll);

  const res = await fetch(API_BASE, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    credentials: "include",
    body: JSON.stringify(poll),
  });

  if (!res.ok) {
    const text = await res.text();
    throw new Error(`Failed: ${res.status} - ${text}`);
  }

  return await res.json();
}

// Fetch a poll by ID with retry logic
export async function getPollById(id, retries = 2) {
  for (let attempt = 0; attempt <= retries; attempt++) {
    try {
      console.log(`Attempting to fetch poll ${id}, attempt ${attempt + 1}`);
      const res = await fetch(`${API_BASE}/${id}`, { 
        credentials: "include",
        cache: "no-cache",
        headers: {
          "Cache-Control": "no-cache",
          "Pragma": "no-cache"
        }
      });
      if (!res.ok) {
        const errorText = await res.text();
        if (res.status === 403) {
          throw new Error("Access denied to this poll");
        }
        if (res.status === 404) {
          throw new Error("Poll not found");
        }
        throw new Error(`Failed to fetch poll: ${res.status} - ${errorText}`);
      }
      const data = await res.json();
      console.log(`Successfully fetched poll ${id}:`, data);
      return data;
    } catch (error) {
      console.error(`Attempt ${attempt + 1} failed:`, error.message);
      if (attempt === retries) {
        if (error.name === 'TypeError' && error.message.includes('fetch')) {
          throw new Error('Network error - please check your connection');
        }
        throw error;
      }
      await new Promise(resolve => setTimeout(resolve, Math.pow(2, attempt) * 1000));
    }
  }
}

export async function getPollDetails(id) {
  return getPollById(id);
}

// Fetch all public polls
export async function getPublicPolls(page = 0, size = 10) {
  try {
    console.log(`Fetching polls from: ${API_BASE}/public?page=${page}&size=${size}`);
    const res = await fetch(`${API_BASE}/public?page=${page}&size=${size}`, { credentials: "include" });
    console.log('Response status:', res.status);
    
    if (!res.ok) {
      const errorText = await res.text();
      console.error('API Error:', errorText);
      throw new Error(`Failed to fetch public polls: ${res.status} - ${errorText}`);
    }
    
    const data = await res.json();
    console.log('API Response data:', data);
    return data;
  } catch (error) {
    console.error('Network error:', error);
    throw error;
  }
}


export async function votePoll(pollId, optionId, username = "anonymous") {
  const res = await fetch(`${API_BASE}/${pollId}/vote`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    credentials: "include",
    body: JSON.stringify({
      optionId,
      username: username.trim() || "anonymous",  
    }),
  });

  if (!res.ok) {
    const text = await res.text();
    throw new Error(`Failed: ${res.status} - ${text}`);
  }

  return await res.json();
}

export async function voteInPoll(pollId, optionId, username = "anonymous") {
  return votePoll(pollId, optionId, username);
}

export async function getPollResults(pollId) {
  const res = await fetch(`${API_BASE}/${pollId}/results`, { credentials: "include" });
  if (!res.ok) throw new Error("Failed to fetch results");
  return await res.json();
}




