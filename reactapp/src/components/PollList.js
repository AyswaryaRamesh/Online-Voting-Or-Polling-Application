import React, { useEffect, useState, useCallback } from "react";
import { Link } from "react-router-dom";
import {getPublicPolls} from "../utils/api";
import Search from './Search';

function PollList() {
  const [polls, setPolls] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(false);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(1);
  const [searchFilters, setSearchFilters] = useState(null);

  const getApiBase = () => {
    if (process.env.NODE_ENV === 'development') {
      return 'http://localhost:8080';
    }
    return '';
  };

  const fetchPolls = useCallback(async () => {
    setLoading(true);
    setError(false);
    
    try {
      let data;
      if (searchFilters) {
        const params = new URLSearchParams();
        if (searchFilters.title) params.append('title', searchFilters.title);
        if (searchFilters.creator) params.append('creator', searchFilters.creator);
        if (searchFilters.status) params.append('status', searchFilters.status);
        params.append('page', page);
        params.append('size', 10);
        
        const response = await fetch(`${getApiBase()}/api/polls/search?${params}`, {
          credentials: 'include'
        });
        if (response.ok) {
          data = await response.json();
        } else {
          throw new Error('Search failed');
        }
      } else {
        data = await getPublicPolls(page);
      }
      
      if (data && Array.isArray(data.content)) {
        setPolls(data.content);
        setTotalPages(data.totalPages || 1);
        setError(false);
      } else if (Array.isArray(data)) {
        setPolls(data);
        setTotalPages(1);
        setError(false);
      } else {
        setPolls([]);
        setError(false);
      }
    } catch (err) {
      console.error("Error fetching polls:", err);
      setError(true);
      setPolls([]);
    } finally {
      setLoading(false);
    }
  }, [page, searchFilters]);

  useEffect(() => {
    fetchPolls();
  }, [page, searchFilters, fetchPolls]);

  const handleSearch = (filters) => {
    setSearchFilters(filters);
    setPage(0);
  };

  const handleClearSearch = () => {
    setSearchFilters(null);
    setPage(0);
  };

  const handleRefresh = () => {
    setPage(0);
    fetchPolls();
  };

  if (loading) return <p>Loading...</p>;
  if (error) {
    return (
      <div className="poll-list-container">
        <div className="Headings" style={{ alignItems: 'center'}}>
          <h1>Public Polls</h1><br/>
          <button className="refresh-button" onClick={handleRefresh} disabled={loading}>Refresh</button><br/><br/>
        </div>
        <Search onSearch={handleSearch} onClear={handleClearSearch} />
        <p>No polls available.</p>
      </div>
    );
  }
  if (polls.length === 0) {
    return (
      <div className="poll-list-container">
        <div className="Headings" style={{ alignItems: 'center'}}>
          <h1>Public Polls</h1><br/>
          <button className="refresh-button" onClick={handleRefresh} disabled={loading}>Refresh</button><br/><br/>
        </div>
        <Search onSearch={handleSearch} onClear={handleClearSearch} />
        <p>No polls available.</p>
      </div>
    );
  }

  return (
    <div className="poll-list-container">
      <div className="Headings" style={{ alignItems: 'center'}}>
        <h1>Public Polls</h1><br/>
        <button className="refresh-button" onClick={handleRefresh} disabled={loading}>Refresh</button><br/><br/>
      </div>
      <Search onSearch={handleSearch} onClear={handleClearSearch} />
    <div className="poll-list">
      {polls.map((poll) => {
        const expired = new Date(poll.expiresAt) < new Date();
        const totalVotes = poll.options ? poll.options.reduce((sum, opt) => sum + (opt.voteCount || 0), 0) : 0;
        return (
          <div key={poll.id} data-testid={`poll-item-${poll.id}`} className="poll-card">
            <Link to={`/polls/${poll.id}`}>
              <h3>{poll.title}</h3>
            </Link>
            <p>{poll.description}</p>
            <p>Created by: {poll.createdBy}</p>
            <p>Status: {poll.status === 'CLOSED' ? 'Closed' : expired ? "Expired" : "Active"}</p>
            <p>Total Votes: {totalVotes}</p>
            <p>Expires: {new Date(poll.expiresAt).toLocaleDateString()}</p>
          </div>
        );
      })}

      {totalPages > 1 && (
        <div className="pagination">
          <button
            disabled={page === 0}
            onClick={() => setPage(page - 1)}
          >
            Prev
          </button>
          <span>Page {page + 1} of {totalPages}</span>
          <button
            disabled={page >= totalPages - 1}
            onClick={() => setPage(page + 1)}
          >
            Next
          </button>
        </div>
      )}
    </div>
    </div>
  );
}

export default PollList;
