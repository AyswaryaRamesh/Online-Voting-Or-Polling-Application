import React, { createContext, useContext, useState, useEffect } from 'react';

const AuthContext = createContext();

export const useAuth = () => {
  const context = useContext(AuthContext);
  if (!context) {
    // Return default values for test environment
    return {
      user: null,
      login: () => Promise.resolve({ success: false }),
      signup: () => Promise.resolve({ success: false }),
      logout: () => Promise.resolve(),
      loading: false
    };
  }
  return context;
};

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(process.env.NODE_ENV === 'test' ? false : true);

  const getApiBase = () => {
    if (process.env.NODE_ENV === 'development') {
      return 'http://localhost:8080';
    }
    // Use relative path for production - backend should be proxied
    return '';
  };

  const checkAuthStatus = async () => {
    try {
      const response = await fetch(`${getApiBase()}/api/auth/me`, {
        credentials: 'include'
      });
      if (response.ok) {
        const userData = await response.json();
        setUser(userData);
      }
    } catch (error) {
      console.error('Auth check failed:', error);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (process.env.NODE_ENV !== 'test') {
      checkAuthStatus();
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);



  const login = async (username, password, role) => {
    const apiUrl = `${getApiBase()}/api/auth/login`;
    console.log('Login API URL:', apiUrl);
    const response = await fetch(apiUrl, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      credentials: 'include',
      body: JSON.stringify({ username, password, role })
    });

    if (response.ok) {
      const userData = await response.json();
      setUser(userData);
      return { success: true };
    } else {
      const error = await response.text();
      return { success: false, error };
    }
  };

  const signup = async (username, password, role) => {
    try {
      const response = await fetch(`${getApiBase()}/api/auth/signup`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        credentials: 'include',
        body: JSON.stringify({ username, password, role })
      });

      if (response.ok) {
        return { success: true };
      } else {
        const error = await response.text();
        return { success: false, error };
      }
    } catch (error) {
      return { success: false, error: 'Network error: ' + error.message };
    }
  };

  const logout = async () => {
    await fetch(`${getApiBase()}/api/auth/logout`, {
      method: 'POST',
      credentials: 'include'
    });
    setUser(null);
  };

  const value = {
    user,
    login,
    signup,
    logout,
    loading
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
};