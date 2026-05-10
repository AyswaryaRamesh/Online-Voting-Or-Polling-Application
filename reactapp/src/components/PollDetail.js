import React, { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import { getPollDetails, voteInPoll, getPollResults } from "../utils/api";
import { useAuth } from "../context/AuthContext";

function PollDetail() {
  const { pollId } = useParams();
  const { user } = useAuth();
  const [poll, setPoll] = useState(null);
  const [selectedOption, setSelectedOption] = useState(null);
  const [error, setError] = useState("");
  const [results, setResults] = useState(null);
  const [showResults, setShowResults] = useState(false);
  const [hasAccess, setHasAccess] = useState(null);
  const [username, setUsername] = useState("");



  useEffect(() => {
    setPoll(null);
    setSelectedOption(null);
    setError("");
    setResults(null);
    setShowResults(false);
    setHasAccess(null);
    setUsername("");
    
    async function fetchPoll() {
      try {
        console.log('Fetching poll details for pollId:', pollId);
        const data = await getPollDetails(pollId);
        console.log('Poll data received:', data);
        setPoll(data);
        setHasAccess(true);
        if (data.hasVoted) {
          setTimeout(async () => {
            try {
              const resultsData = await getPollResults(pollId);
              setResults(resultsData);
              setShowResults(true);
            } catch (resultsError) {
              console.error('Failed to load results:', resultsError);
            }
          }, 100);
        }
      } catch (err) {
        console.error('Poll loading error:', err);
        console.error('Error details:', err.message);
        setError(`Failed to load poll: ${err.message}`);
        setHasAccess(false);
      }
    }
    fetchPoll();
  }, [pollId]);

  const handleVote = async () => {
    if (poll.status === 'CLOSED') {
      setError("This poll is closed and no longer accepting votes.");
      return;
    }
    if (!selectedOption) {
      setError("Please select an option before voting.");
      return;
    }
    
    const voterName = poll.allowAnonymous ? "anonymous" : (user?.username || "");
    
    if (!voterName && !poll.allowAnonymous) {
      setError("Please log in to vote in this poll.");
      return;
    }
    
    try {
      await voteInPoll(pollId, selectedOption, voterName);
      const resultsData = await getPollResults(pollId);

       setPoll((prev) => ({
      ...prev,
      options: prev.options.map((o) => {
        const updated = resultsData.options.find((r) => r.id === o.id);
        return updated ? { ...o, voteCount: updated.voteCount } : o;
        }),
      }));

      setResults(resultsData);
      setShowResults(true);
      setSelectedOption(null);
      setError("");
    } 
    catch (err) {
      console.error("Voting error:", err);
      if (err.message && (err.message.includes('Already voted') || err.message.includes('403'))) {
        try {
          const resultsData = await getPollResults(pollId);
          setResults(resultsData);
          setShowResults(true);
        } catch (e) {}
      }
      setError(err.message);
    }
  };

  const handleShowResults = async () => {
    try {
      const data = await getPollResults(pollId);
      setResults(data);
      setShowResults(true);
      setError("");
    } catch (err) {
      console.error("Results error:", err);
      setError("Failed to load results.");
    }
  };

  if (hasAccess === null) return <p data-testid="loading">Loading...</p>;
  if (hasAccess === false) return <p>Access denied to this poll.</p>;
  if (!poll) return <p data-testid="loading">Loading...</p>;

  return (
    <div className="poll-detail" data-testid="poll-detail">
      <h2>{poll.title}</h2>
      {error && <p style={{color: 'red'}}>{error}</p>}
      <p>{poll.description}</p>
      <p>Created By: {poll.createdBy}</p>
      <p>Type: {poll.public ? 'Public' : 'Private'}</p>
      <p>Status: {poll.status || 'OPEN'}</p>
      <p>Expires At: {new Date(poll.expiresAt).toLocaleDateString()}</p>
      {!poll.allowAnonymous && (
        <p>Voting as: {user?.username || 'Not logged in'}</p>
      )}

      <div>
        {poll.options.map((opt) => (
          <label key={opt.id}>
            <input
              type="radio"
              name="option"
              value={opt.id}
              data-testid={`option-radio-${opt.id}`}
              onChange={() => setSelectedOption(opt.id)}
            />
            {opt.text}
            <br/>
          </label>
        ))}
      </div>
      
      {!poll.allowAnonymous && (
        <label>
          Username *
          <input
            type="text"
            value={user?.username || username}
            readOnly
            style={{backgroundColor: '#f0f0f0', cursor: 'not-allowed'}}
          />
        </label>
      )}
      <br/><br/>
      {!showResults && (
        <button
          className="SubmitVote"
          onClick={handleVote}
          disabled={poll.status === 'CLOSED'}
        >
          {poll.status === 'CLOSED' ? 'Poll Closed' : 'Submit Vote'}
        </button>
      )}
      <button className="ShowResult" onClick={handleShowResults}>Show Results</button>

      {showResults && results && (
        <div className="results" data-testid="results-container">
          <h3>Results</h3>
          <p><span>Total Votes:</span> {results.totalVotes}</p>
          {results.options.map((option) => (
            <div key={option.id}>
              <span>{option.text}</span>
              <span>{(option.percentage || 0).toFixed(1)}%</span>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}

export default PollDetail;
