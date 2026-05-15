import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import axios from 'axios';
import { useAuth } from '../../contexts/AuthContext';
import { BuildingOfficeIcon, UserGroupIcon, FolderIcon, BriefcaseIcon } from '@heroicons/react/24/outline';

const OrganizationDetails = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const { user } = useAuth();
  const [organization, setOrganization] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchOrganization();
  }, [id]);

  const fetchOrganization = async () => {
    try {
      const response = await axios.get(`/api/organizations/${id}`);
      setOrganization(response.data);
    } catch (error) {
      console.error('Failed to fetch organization:', error);
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center h-64">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-primary-600"></div>
      </div>
    );
  }

  if (!organization) {
    return (
      <div className="text-center py-12">
        <BuildingOfficeIcon className="mx-auto h-12 w-12 text-gray-400" />
        <h3 className="mt-2 text-sm font-medium text-gray-900">Organization not found</h3>
        <p className="mt-1 text-sm text-gray-500">The organization you're looking for doesn't exist.</p>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">{organization.name}</h1>
          <p className="mt-1 text-sm text-gray-600">{organization.description}</p>
        </div>
        <div className="flex space-x-3">
          <button onClick={() => navigate(`/organizations/${id}/edit`)} className="btn-secondary">
            Edit Organization
          </button>
        </div>
      </div>

      <div className="grid grid-cols-1 gap-6 lg:grid-cols-3">
        <div className="lg:col-span-2 space-y-6">
          <div className="card">
            <h3 className="text-lg font-medium text-gray-900 mb-4">Organization Information</h3>
            <div className="grid grid-cols-1 gap-4">
              <div>
                <label className="block text-sm font-medium text-gray-700">Industry</label>
                <p className="mt-1 text-sm text-gray-900">{organization.industry || 'Not specified'}</p>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700">Size</label>
                <p className="mt-1 text-sm text-gray-900">{organization.size || 'Not specified'}</p>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700">Website</label>
                <p className="mt-1 text-sm text-gray-900">
                  {organization.website ? (
                    <a href={organization.website} target="_blank" rel="noopener noreferrer" className="text-primary-600 hover:text-primary-800">
                      {organization.website}
                    </a>
                  ) : 'Not specified'}
                </p>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700">Address</label>
                <p className="mt-1 text-sm text-gray-900">
                  {organization.address ? (
                    <>
                      {organization.address}<br />
                      {organization.city && organization.city}, {organization.country}<br />
                      {organization.postalCode}
                    </>
                  ) : 'Not specified'}
                </p>
              </div>
            </div>
          </div>

          <div className="card">
            <h3 className="text-lg font-medium text-gray-900 mb-4">Contact Information</h3>
            <div className="grid grid-cols-1 gap-4">
              <div>
                <label className="block text-sm font-medium text-gray-700">Email</label>
                <p className="mt-1 text-sm text-gray-900">{organization.email || 'Not specified'}</p>
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700">Phone</label>
                <p className="mt-1 text-sm text-gray-900">{organization.phoneNumber || 'Not specified'}</p>
              </div>
            </div>
          </div>
        </div>

        <div className="space-y-6">
          <div className="card">
            <h3 className="text-lg font-medium text-gray-900 mb-4">Status</h3>
            <div className="space-y-4">
              <div className="flex items-center justify-between">
                <span className="text-sm font-medium text-gray-700">Status</span>
                <span className={`inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium ${
                  organization.active ? 'bg-green-100 text-green-800' : 'bg-red-100 text-red-800'
                }`}>
                  {organization.active ? 'Active' : 'Inactive'}
                </span>
              </div>
              <div className="flex items-center justify-between">
                <span className="text-sm font-medium text-gray-700">Subscription</span>
                <span className="text-sm text-gray-900">{organization.subscriptionPlan || 'FREE'}</span>
              </div>
            </div>
          </div>

          <div className="card">
            <h3 className="text-lg font-medium text-gray-900 mb-4">Quick Actions</h3>
            <div className="space-y-3">
              <a href={`/users?organization=${id}`} className="btn-primary block text-center">
                <UserGroupIcon className="h-4 w-4 mr-2 inline" />
                View Users
              </a>
              <a href={`/projects?organization=${id}`} className="btn-secondary block text-center">
                <FolderIcon className="h-4 w-4 mr-2 inline" />
                View Projects
              </a>
              <a href={`/jobs?organization=${id}`} className="btn-secondary block text-center">
                <BriefcaseIcon className="h-4 w-4 mr-2 inline" />
                View Jobs
              </a>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default OrganizationDetails;
