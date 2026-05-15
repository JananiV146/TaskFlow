import React, { createContext, useContext, useState, useEffect } from 'react';
import axios from 'axios';
import toast from 'react-hot-toast';

const AuthContext = createContext();

export const useAuth = () => {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
};

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);
  const [token, setToken] = useState(localStorage.getItem('token'));

  useEffect(() => {
    if (token) {
      axios.defaults.headers.common['Authorization'] = `Bearer ${token}`;
      fetchCurrentUser();
    } else {
      setLoading(false);
    }
  }, [token]);

  const fetchCurrentUser = async () => {
    try {
      const response = await axios.get('/api/auth/me');
      setUser(response.data);
    } catch (error) {
      console.error('Failed to fetch current user:', error);
      logout();
    } finally {
      setLoading(false);
    }
  };

  const login = async (credentials) => {
    try {
      const response = await axios.post('/api/auth/login', credentials);
      const { token: newToken, userInfo } = response.data;
      
      localStorage.setItem('token', newToken);
      setToken(newToken);
      axios.defaults.headers.common['Authorization'] = `Bearer ${newToken}`;
      setUser(userInfo);
      
      toast.success('Login successful!');
      return { success: true };
    } catch (error) {
      const message = error.response?.data?.message || 'Login failed';
      toast.error(message);
      return { success: false, error: message };
    }
  };

  const logout = () => {
    localStorage.removeItem('token');
    setToken(null);
    delete axios.defaults.headers.common['Authorization'];
    setUser(null);
    toast.success('Logged out successfully');
  };

  const hasRole = (roles) => {
    if (!user || !roles) return false;
    return Array.isArray(roles) ? roles.includes(user.role) : user.role === roles;
  };

  const canCreateUsers = () => {
    return user && (user.role === 'SUPER_ADMIN' || user.role === 'ORGANIZATION_ADMIN');
  };

  const canCreateProjects = () => {
    return user && (user.role === 'SUPER_ADMIN' || user.role === 'ORGANIZATION_ADMIN' || 
                   user.role === 'MANAGER' || user.role === 'TEAM_LEAD');
  };

  const canCreateTasks = () => {
    return user && (user.role === 'SUPER_ADMIN' || user.role === 'ORGANIZATION_ADMIN' || 
                   user.role === 'MANAGER' || user.role === 'TEAM_LEAD');
  };

  const canCreateJobs = () => {
    return user && (user.role === 'SUPER_ADMIN' || user.role === 'ORGANIZATION_ADMIN' || 
                   user.role === 'MANAGER' || user.role === 'TEAM_LEAD');
  };

  const value = {
    user,
    token,
    loading,
    login,
    logout,
    hasRole,
    canCreateUsers,
    canCreateProjects,
    canCreateTasks,
    canCreateJobs,
  };

  return (
    <AuthContext.Provider value={value}>
      {children}
    </AuthContext.Provider>
  );
};
