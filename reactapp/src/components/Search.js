import React, { useState } from 'react';

const Search = ({ onSearch, onClear }) => {
  const [filters, setFilters] = useState({
    title: '',
    creator: '',
    status: ''
  });

  const handleInputChange = (e) => {
    const { name, value } = e.target;
    setFilters(prev => ({
      ...prev,
      [name]: value
    }));
  };

  const handleSearch = (e) => {
    e.preventDefault();
    onSearch(filters);
  };

  const handleClear = () => {
    setFilters({
      title: '',
      creator: '',
      status: ''
    });
    onClear();
  };

  return (
    <div className="search-container">
      <form onSubmit={handleSearch} className="search-form">
        <div className="search-fields">
          <input
            type="text"
            name="title"
            placeholder="Search by title..."
            value={filters.title}
            onChange={handleInputChange}
            className="search-input"
          />
          <input
            type="text"
            name="creator"
            placeholder="Search by creator..."
            value={filters.creator}
            onChange={handleInputChange}
            className="search-input"
          />
          <select
            name="status"
            value={filters.status}
            onChange={handleInputChange}
            className="search-select"
          >
            <option value="">All Status</option>
            <option value="OPEN">Open</option>
            <option value="CLOSED">Closed</option>
          </select>
        </div>
        <div className="search-buttons">
          <button type="submit" className="search-button">
            Search
          </button>
          <button type="button" onClick={handleClear} className="clear-button">
            Clear
          </button>
        </div>
      </form>
    </div>
  );
};

export default Search;