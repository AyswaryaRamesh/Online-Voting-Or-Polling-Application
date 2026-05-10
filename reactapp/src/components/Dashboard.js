import React, { useState, useEffect, useCallback } from 'react';
import { useAuth } from '../context/AuthContext';
import { useNavigate } from 'react-router-dom';

const Dashboard = () => {
  const [polls, setPolls] = useState([]);
  const [loading, setLoading] = useState(true);
  const { user } = useAuth();
  const navigate = useNavigate();

  const getApiBase = () => {
    if (process.env.NODE_ENV === 'development') {
      return 'https://8080-ecacdeadcaaafddceacedaddbbebaeae.premiumproject.examly.io';
    }
    return '';
  };

  const fetchDashboardPolls = useCallback(async () => {
    try {
      const response = await fetch(`${getApiBase()}/api/polls/dashboard`, {
        credentials: 'include'
      });
      if (response.ok) {
        const data = await response.json();
        const pollsWithResults = await Promise.all(
          data.map(async (poll) => {
            try {
              const resultsResponse = await fetch(`${getApiBase()}/api/polls/${poll.id}/results`, {
                credentials: 'include'
              });
              if (resultsResponse.ok) {
                const results = await resultsResponse.json();
                return { ...poll, results };
              }
            } catch (error) {
              console.error(`Error fetching results for poll ${poll.id}:`, error);
            }
            return poll;
          })
        );
        setPolls(pollsWithResults);
      }
    } catch (error) {
      console.error('Error fetching dashboard polls:', error);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    fetchDashboardPolls();
  }, [fetchDashboardPolls]);

  const deletePoll = async (pollId) => {
    if (window.confirm('Are you sure you want to delete this poll?')) {
      try {
        const response = await fetch(`${getApiBase()}/api/polls/${pollId}`, {
          method: 'DELETE',
          credentials: 'include'
        });
        if (response.ok) {
          setPolls(polls.filter(poll => poll.id !== pollId));
          alert('Poll deleted successfully!');
        } else {
          const errorText = await response.text();
          console.error('Delete failed:', response.status, errorText);
          alert(`Failed to delete poll: ${response.status} - ${errorText}`);
        }
      } catch (error) {
        console.error('Error deleting poll:', error);
        alert('Error deleting poll. Please try again.');
      }
    }
  };

  const closePoll = async (pollId) => {
    if (window.confirm('Are you sure you want to close this poll?')) {
      try {
        const response = await fetch(`${getApiBase()}/api/polls/${pollId}/close`, {
          method: 'PUT',
          credentials: 'include'
        });
        if (response.ok) {
          fetchDashboardPolls();
        }
      } catch (error) {
        console.error('Error closing poll:', error);
      }
    }
  };



  if (loading) return <div>Loading dashboard...</div>;

  return (
    <div className="dashboard-container">
      <h2>My Dashboard</h2>
      <p>Welcome, {user?.username} ({user?.role})</p>
      
      {polls.length === 0 ? (
        <p>No polls available.</p>
      ) : (
        <div className="polls-grid">
          {polls.map(poll => (
            <div key={poll.id} className="poll-card">
              <h3>{poll.title}</h3>
              <p>{poll.description}</p>
              <p>Created by: {poll.createdBy}</p>
              <p>Type: {poll.public ? 'Public' : 'Private'}</p>
              <p>Status: {poll.status || 'OPEN'}</p>
              <p>Expires: {new Date(poll.expiresAt).toLocaleDateString()}</p>
              
              {poll.results && (
                <div className="poll-results">
                  <p><strong>Total Votes: {poll.results.totalVotes}</strong></p>
                  {poll.results.options.map(option => (
                    <div key={option.id} style={{fontSize: '0.9em', margin: '2px 0'}}>
                      {option.text}: {option.voteCount} ({option.percentage.toFixed(1)}%)
                    </div>
                  ))}
                </div>
              )}
              

              
              <div className="poll-actions">
                <button 
                  onClick={() => navigate(`/polls/${poll.id}`)}
                  className="view-button"
                >
                  View Poll
                </button>
                {(poll.createdBy === user?.username || user?.role === 'ADMIN') && poll.status !== 'CLOSED' && (
                  <button 
                    onClick={() => closePoll(poll.id)}
                    className="close-button"
                  >
                    Close Poll
                  </button>
                )}
                {(poll.createdBy === user?.username || user?.role === 'ADMIN') && (
                  <button 
                    onClick={() => deletePoll(poll.id)}
                    className="delete-button"
                  >
                    Delete
                  </button>
                )}
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

export default Dashboard;