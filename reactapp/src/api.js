import axios from "axios";
import { API_BASE_URL } from "./utils/constants";

const api = {
  getPublicPolls: async (page = 0, size = 5) => {
    const response = await axios.get(`${API_BASE_URL}/polls/public?page=${page}&size=${size}`);
    return response.data;
  },

  getPollById: async (pollId) => {
    const response = await axios.get(`${API_BASE_URL}/polls/${pollId}`);
    return response.data;
  },

  createPoll: async (pollData) => {
    const response = await axios.post(`${API_BASE_URL}/polls`, pollData);
    return response.data;
  },

  votePoll: async (pollId, optionId, username) => {
    const response = await axios.post(`${API_BASE_URL}/polls/${pollId}/vote`, { optionId, username });
    return response.data;
  },
};

export default api;
