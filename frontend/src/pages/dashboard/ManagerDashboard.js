import React, { useState, useEffect } from 'react';
import axios from 'axios';
import { useAuth } from '../../contexts/AuthContext';
import {
  FolderIcon,
  CheckIcon,
  UserGroupIcon,
  BriefcaseIcon,
  ClockIcon,
} from '@heroicons/react/24/outline';
import { BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, PieChart, Pie, Cell } from 'recharts';

const ManagerDashboard = () => {
  const { user } = useAuth();
  const [stats, setStats] = useState({
    totalProjects: 0,
    totalTasks: 0,
    completedTasks: 0,
    teamMembers: 0,
    activeJobs: 0,
  });
  const [projects, setProjects] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchDashboardData();
  }, []);

  const fetchDashboardData = async () => {
    try {
      const [projectsRes, tasksRes, usersRes, jobsRes] = await Promise.all([
        axios.get(`/api/projects/manager/${user.id}`),
        axios.get(`/api/tasks/organization/${user.organizationId}`),
        axios.get(`/api/users/organization/${user.organizationId}`),
        axios.get(`/api/jobs/organization/${user.organizationId}/active`),
      ]);

      const allTasks = tasksRes.data;
      const completedTasks = allTasks.filter(task => task.status === 'COMPLETED').length;
      const teamMembers = usersRes.data.filter(u => u.role === 'EMPLOYEE').length;

      setStats({
        totalProjects: projectsRes.data.length,
        totalTasks: allTasks.length,
        completedTasks,
        teamMembers,
        activeJobs: jobsRes.data.length,
      });

      setProjects(projectsRes.data);
    } catch (error) {
      console.error('Failed to fetch dashboard data:', error);
    } finally {
      setLoading(false);
    }
  };

  const chartData = [
    { name: 'Projects', value: stats.totalProjects, color: '#3b82f6' },
    { name: 'Tasks', value: stats.totalTasks, color: '#10b981' },
    { name: 'Completed', value: stats.completedTasks, color: '#f59e0b' },
    { name: 'Team Members', value: stats.teamMembers, color: '#ef4444' },
    { name: 'Active Jobs', value: stats.activeJobs, color: '#8b5cf6' },
  ];

  const taskStatusData = [
    { name: 'Completed', value: stats.completedTasks, color: '#10b981' },
    { name: 'Remaining', value: stats.totalTasks - stats.completedTasks, color: '#6b7280' },
  ];

  const statCards = [
    {
      name: 'Total Projects',
      value: stats.totalProjects,
      icon: FolderIcon,
      color: 'bg-blue-500',
    },
    {
      name: 'Total Tasks',
      value: stats.totalTasks,
      icon: CheckIcon,
      color: 'bg-green-500',
    },
    {
      name: 'Completed Tasks',
      value: stats.completedTasks,
      icon: ClockIcon,
      color: 'bg-yellow-500',
    },
    {
      name: 'Team Members',
      value: stats.teamMembers,
      icon: UserGroupIcon,
      color: 'bg-red-500',
    },
    {
      name: 'Active Jobs',
      value: stats.activeJobs,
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
        <h1 className="text-2xl font-bold text-gray-900">Manager Dashboard</h1>
        <p className="mt-1 text-sm text-gray-600">
          Manage your projects and team performance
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
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <div className="card">
          <h3 className="text-lg font-medium text-gray-900 mb-4">Overview</h3>
          <ResponsiveContainer width="100%" height={250}>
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
          <h3 className="text-lg font-medium text-gray-900 mb-4">Task Completion</h3>
          <ResponsiveContainer width="100%" height={250}>
            <PieChart>
              <Pie
                data={taskStatusData}
                cx="50%"
                cy="50%"
                labelLine={false}
                label={({ name, percent }) => `${name} ${(percent * 100).toFixed(0)}%`}
                outerRadius={80}
                fill="#8884d8"
                dataKey="value"
              >
                {taskStatusData.map((entry, index) => (
                  <Cell key={`cell-${index}`} fill={entry.color} />
                ))}
              </Pie>
              <Tooltip />
            </PieChart>
          </ResponsiveContainer>
        </div>

        <div className="card">
          <h3 className="text-lg font-medium text-gray-900 mb-4">Recent Projects</h3>
          <div className="space-y-3">
            {projects.length === 0 ? (
              <p className="text-gray-500 text-sm">No projects yet.</p>
            ) : (
              projects.slice(0, 4).map((project) => (
                <div key={project.id} className="flex items-center justify-between p-2 bg-gray-50 rounded">
                  <div className="flex-1">
                    <p className="text-sm font-medium text-gray-900 truncate">{project.name}</p>
                    <p className="text-xs text-gray-500">{project.status}</p>
                  </div>
                  <div className="ml-2">
                    <div className="text-xs font-medium text-gray-700">
                      {project.progress || 0}%
                    </div>
                  </div>
                </div>
              ))
            )}
          </div>
        </div>
      </div>

      {/* Quick Actions */}
      <div className="card">
        <h3 className="text-lg font-medium text-gray-900 mb-4">Quick Actions</h3>
        <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-4">
          <a
            href="/projects/new"
            className="btn-primary text-center block"
          >
            Create Project
          </a>
          <a
            href="/tasks/new"
            className="btn-primary text-center block"
          >
            Create Task
          </a>
          <a
            href="/jobs/new"
            className="btn-primary text-center block"
          >
            Post Job
          </a>
          <a
            href="/kanban"
            className="btn-secondary text-center block"
          >
            Kanban Board
          </a>
        </div>
      </div>
    </div>
  );
};

export default ManagerDashboard;
