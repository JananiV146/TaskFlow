import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import axios from 'axios';
import { useAuth } from '../../contexts/AuthContext';
import { BriefcaseIcon, PlusIcon, PencilIcon, TrashIcon } from '@heroicons/react/24/outline';

const JobList = () => {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [jobs, setJobs] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchJobs();
  }, []);

  const fetchJobs = async () => {
    try {
      let url;
      if (user.role === 'SUPER_ADMIN') {
        url = '/api/jobs/active';
      } else {
        url = `/api/jobs/organization/${user.organizationId}`;
      }
      
      const response = await axios.get(url);
      setJobs(response.data);
    } catch (error) {
      console.error('Failed to fetch jobs:', error);
    } finally {
      setLoading(false);
    }
  };

  const getPriorityColor = (priority) => {
    switch (priority) {
      case 'LOW':
        return 'bg-gray-100 text-gray-800';
      case 'MEDIUM':
        return 'bg-blue-100 text-blue-800';
      case 'HIGH':
        return 'bg-orange-100 text-orange-800';
      case 'URGENT':
        return 'bg-red-100 text-red-800';
      default:
        return 'bg-gray-100 text-gray-800';
    }
  };

  const getTypeColor = (type) => {
    switch (type) {
      case 'FULL_TIME':
        return 'bg-green-100 text-green-800';
      case 'PART_TIME':
        return 'bg-blue-100 text-blue-800';
      case 'CONTRACT':
        return 'bg-purple-100 text-purple-800';
      case 'INTERNSHIP':
        return 'bg-yellow-100 text-yellow-800';
      default:
        return 'bg-gray-100 text-gray-800';
    }
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center h-64">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-primary-600"></div>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">Job Postings</h1>
          <p className="mt-1 text-sm text-gray-600">
            Manage job openings and recruitment
          </p>
        </div>
        {(user.role === 'SUPER_ADMIN' || user.role === 'ORGANIZATION_ADMIN' || user.role === 'MANAGER' || user.role === 'TEAM_LEAD') && (
          <button onClick={() => navigate('/jobs/new')} className="btn-primary flex items-center">
            <PlusIcon className="h-4 w-4 mr-2" />
            Create Job Posting
          </button>
        )}
      </div>

      <div className="card">
        <div className="overflow-x-auto">
          <table className="min-w-full divide-y divide-gray-200">
            <thead className="bg-gray-50">
              <tr>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  Position
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  Type
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  Priority
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  Location
                </th>
                <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                  Posted Date
                </th>
                <th className="relative px-6 py-3">
                  <span className="sr-only">Actions</span>
                </th>
              </tr>
            </thead>
            <tbody className="bg-white divide-y divide-gray-200">
              {jobs.map((job) => (
                <tr key={job.id} className="hover:bg-gray-50">
                  <td className="px-6 py-4 whitespace-nowrap">
                    <div className="flex items-center">
                      <BriefcaseIcon className="h-5 w-5 text-gray-400 mr-3" />
                      <div>
                        <div className="text-sm font-medium text-gray-900">
                          <button onClick={() => navigate(`/jobs/${job.id}`)} className="hover:text-primary-600">
                            {job.title}
                          </button>
                        </div>
                        <div className="text-sm text-gray-500">{job.departmentId}</div>
                      </div>
                    </div>
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap">
                    <span className={`inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium ${getTypeColor(job.employmentType)}`}>
                      {job.employmentType?.replace('_', ' ')}
                    </span>
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap">
                    <span className={`inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium ${getPriorityColor(job.priority)}`}>
                      {job.priority}
                    </span>
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                    {job.location || 'Remote'}
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                    {job.postedDate ? new Date(job.postedDate).toLocaleDateString() : 'Unknown'}
                  </td>
                  <td className="px-6 py-4 whitespace-nowrap text-right text-sm font-medium">
                    <button onClick={() => navigate(`/jobs/${job.id}`)} className="text-primary-600 hover:text-primary-900 mr-3">
                      View
                    </button>
                    {(user.role === 'SUPER_ADMIN' || user.role === 'ORGANIZATION_ADMIN' || user.role === 'MANAGER' || user.role === 'TEAM_LEAD') && (
                      <button onClick={() => navigate(`/jobs/${job.id}/edit`)} className="text-gray-600 hover:text-gray-900">
                        Edit
                      </button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
        {jobs.length === 0 && (
          <div className="text-center py-12">
            <BriefcaseIcon className="mx-auto h-12 w-12 text-gray-400" />
            <h3 className="mt-2 text-sm font-medium text-gray-900">No job postings</h3>
            <p className="mt-1 text-sm text-gray-500">
              {user.role === 'EMPLOYEE' ? 'No job openings available at the moment.' : 'Get started by creating a new job posting.'}
            </p>
            {(user.role === 'SUPER_ADMIN' || user.role === 'ORGANIZATION_ADMIN' || user.role === 'MANAGER' || user.role === 'TEAM_LEAD') && (
              <div className="mt-6">
                <button onClick={() => navigate('/jobs/new')} className="btn-primary">
                  <PlusIcon className="h-4 w-4 mr-2" />
                  New Job Posting
                </button>
              </div>
            )}
          </div>
        )}
      </div>
    </div>
  );
};

export default JobList;
