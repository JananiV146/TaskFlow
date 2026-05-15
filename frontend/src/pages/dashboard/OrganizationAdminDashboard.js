import React, { useState, useEffect } from 'react';
import axios from 'axios';
import { useAuth } from '../../contexts/AuthContext';
import {
  BuildingOfficeIcon,
  UserGroupIcon,
  FolderIcon,
  CheckIcon,
  BriefcaseIcon,
} from '@heroicons/react/24/outline';
import { BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer } from 'recharts';

const OrganizationAdminDashboard = () => {
  const { user } = useAuth();
  const [stats, setStats] = useState({
    totalUsers: 0,
    totalDepartments: 0,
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
      const [usersRes, departmentsRes, projectsRes, tasksRes, jobsRes] = await Promise.all([
        axios.get(`/api/users/organization/${user.organizationId}`),
        axios.get(`/api/departments/organization/${user.organizationId}`),
        axios.get(`/api/projects/organization/${user.organizationId}`),
        axios.get(`/api/tasks/organization/${user.organizationId}`),
        axios.get(`/api/jobs/organization/${user.organizationId}/active`),
      ]);

      setStats({
        totalUsers: usersRes.data.length,
        totalDepartments: departmentsRes.data.length,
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
    { name: 'Users', value: stats.totalUsers, color: '#10b981' },
    { name: 'Departments', value: stats.totalDepartments, color: '#3b82f6' },
    { name: 'Projects', value: stats.totalProjects, color: '#f59e0b' },
    { name: 'Tasks', value: stats.totalTasks, color: '#ef4444' },
    { name: 'Jobs', value: stats.totalJobs, color: '#8b5cf6' },
  ];

  const statCards = [
    {
      name: 'Total Users',
      value: stats.totalUsers,
      icon: UserGroupIcon,
      color: 'bg-green-500',
    },
    {
      name: 'Departments',
      value: stats.totalDepartments,
      icon: BuildingOfficeIcon,
      color: 'bg-blue-500',
    },
    {
      name: 'Projects',
      value: stats.totalProjects,
      icon: FolderIcon,
      color: 'bg-yellow-500',
    },
    {
      name: 'Tasks',
      value: stats.totalTasks,
      icon: CheckIcon,
      color: 'bg-red-500',
    },
    {
      name: 'Active Jobs',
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
        <h1 className="text-2xl font-bold text-gray-900">Organization Admin Dashboard</h1>
        <p className="mt-1 text-sm text-gray-600">
          Manage your organization's projects, users, and resources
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
          <h3 className="text-lg font-medium text-gray-900 mb-4">Organization Overview</h3>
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
          <h3 className="text-lg font-medium text-gray-900 mb-4">Quick Stats</h3>
          <div className="space-y-4">
            {chartData.map((item) => (
              <div key={item.name} className="flex items-center justify-between">
                <div className="flex items-center">
                  <div
                    className="w-3 h-3 rounded-full mr-3"
                    style={{ backgroundColor: item.color }}
                  ></div>
                  <span className="text-sm font-medium text-gray-700">{item.name}</span>
                </div>
                <span className="text-sm font-bold text-gray-900">{item.value}</span>
              </div>
            ))}
          </div>
        </div>
      </div>

      {/* Quick Actions */}
      <div className="card">
        <h3 className="text-lg font-medium text-gray-900 mb-4">Quick Actions</h3>
        <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-4">
          <a
            href="/users/new"
            className="btn-primary text-center block"
          >
            Create User
          </a>
          <a
            href="/departments/new"
            className="btn-primary text-center block"
          >
            Create Department
          </a>
          <a
            href="/projects/new"
            className="btn-primary text-center block"
          >
            Create Project
          </a>
          <a
            href="/jobs/new"
            className="btn-primary text-center block"
          >
            Post Job
          </a>
        </div>
      </div>
    </div>
  );
};

export default OrganizationAdminDashboard;
