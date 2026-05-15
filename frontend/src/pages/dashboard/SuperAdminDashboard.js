import React, { useState, useEffect } from 'react';
import axios from 'axios';
import {
  BuildingOfficeIcon,
  UserGroupIcon,
  FolderIcon,
  CheckIcon,
  BriefcaseIcon,
} from '@heroicons/react/24/outline';
import { BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, PieChart, Pie, Cell } from 'recharts';

const SuperAdminDashboard = () => {
  const [stats, setStats] = useState({
    totalOrganizations: 0,
    totalUsers: 0,
    totalProjects: 0,
    totalTasks: 0,
    totalJobs: 0,
  });
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchDashboardStats();
  }, []);

  const fetchDashboardStats = async () => {
    try {
      const [orgsRes, usersRes, projectsRes, tasksRes, jobsRes] = await Promise.all([
        axios.get('/api/organizations'),
        axios.get('/api/users/organization/all'),
        axios.get('/api/projects/organization/all'),
        axios.get('/api/tasks/organization/all'),
        axios.get('/api/jobs/active'),
      ]);

      setStats({
        totalOrganizations: orgsRes.data.length,
        totalUsers: usersRes.data.length,
        totalProjects: projectsRes.data.length,
        totalTasks: tasksRes.data.length,
        totalJobs: jobsRes.data.length,
      });
    } catch (error) {
      console.error('Failed to fetch dashboard stats:', error);
    } finally {
      setLoading(false);
    }
  };

  const chartData = [
    { name: 'Organizations', value: stats.totalOrganizations, color: '#3b82f6' },
    { name: 'Users', value: stats.totalUsers, color: '#10b981' },
    { name: 'Projects', value: stats.totalProjects, color: '#f59e0b' },
    { name: 'Tasks', value: stats.totalTasks, color: '#ef4444' },
    { name: 'Jobs', value: stats.totalJobs, color: '#8b5cf6' },
  ];

  const statCards = [
    {
      name: 'Total Organizations',
      value: stats.totalOrganizations,
      icon: BuildingOfficeIcon,
      color: 'bg-blue-500',
    },
    {
      name: 'Total Users',
      value: stats.totalUsers,
      icon: UserGroupIcon,
      color: 'bg-green-500',
    },
    {
      name: 'Total Projects',
      value: stats.totalProjects,
      icon: FolderIcon,
      color: 'bg-yellow-500',
    },
    {
      name: 'Total Tasks',
      value: stats.totalTasks,
      icon: CheckIcon,
      color: 'bg-red-500',
    },
    {
      name: 'Total Jobs',
      value: stats.totalJobs,
      icon: BriefcaseIcon,
      color: 'bg-purple-500',
    },
  ];

  if (loading) {
    return (
      <div className="flex items-center justify-center h-64">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-primary-600"></div>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-gray-900">Super Admin Dashboard</h1>
        <p className="mt-1 text-sm text-gray-600">
          Welcome to TaskFlow Super Admin Dashboard
        </p>
      </div>

      {/* Stats Grid */}
      <div className="grid grid-cols-1 gap-5 sm:grid-cols-2 lg:grid-cols-5">
        {statCards.map((stat) => {
          const Icon = stat.icon;
          return (
            <div key={stat.name} className="card">
              <div className="flex items-center">
                <div className={`flex-shrink-0 p-3 rounded-lg ${stat.color}`}>
                  <Icon className="h-6 w-6 text-white" />
                </div>
                <div className="ml-5 w-0 flex-1">
                  <dl>
                    <dt className="text-sm font-medium text-gray-500 truncate">
                      {stat.name}
                    </dt>
                    <dd className="text-lg font-medium text-gray-900">
                      {stat.value}
                    </dd>
                  </dl>
                </div>
              </div>
            </div>
          );
        })}
      </div>

      {/* Charts */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div className="card">
          <h3 className="text-lg font-medium text-gray-900 mb-4">Platform Overview</h3>
          <ResponsiveContainer width="100%" height={300}>
            <BarChart data={chartData}>
              <CartesianGrid strokeDasharray="3 3" />
              <XAxis dataKey="name" />
              <YAxis />
              <Tooltip />
              <Bar dataKey="value" fill="#3b82f6" />
            </BarChart>
          </ResponsiveContainer>
        </div>

        <div className="card">
          <h3 className="text-lg font-medium text-gray-900 mb-4">Distribution</h3>
          <ResponsiveContainer width="100%" height={300}>
            <PieChart>
              <Pie
                data={chartData}
                cx="50%"
                cy="50%"
                labelLine={false}
                label={({ name, percent }) => `${name} ${(percent * 100).toFixed(0)}%`}
                outerRadius={80}
                fill="#8884d8"
                dataKey="value"
              >
                {chartData.map((entry, index) => (
                  <Cell key={`cell-${index}`} fill={entry.color} />
                ))}
              </Pie>
              <Tooltip />
            </PieChart>
          </ResponsiveContainer>
        </div>
      </div>

      {/* Quick Actions */}
      <div className="card">
        <h3 className="text-lg font-medium text-gray-900 mb-4">Quick Actions</h3>
        <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-4">
          <a
            href="/organizations/new"
            className="btn-primary text-center block"
          >
            Create Organization
          </a>
          <a
            href="/users/new"
            className="btn-primary text-center block"
          >
            Create Organization Admin
          </a>
          <a
            href="/organizations"
            className="btn-secondary text-center block"
          >
            View Organizations
          </a>
          <a
            href="/users"
            className="btn-secondary text-center block"
          >
            View Users
          </a>
        </div>
      </div>
    </div>
  );
};

export default SuperAdminDashboard;
