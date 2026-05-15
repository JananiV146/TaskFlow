import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import axios from 'axios';
import { useAuth } from '../../contexts/AuthContext';
import toast from 'react-hot-toast';

const CreateDepartment = () => {
  const navigate = useNavigate();
  const { user } = useAuth();
  const [loading, setLoading] = useState(false);
  const [users, setUsers] = useState([]);

  const { register, handleSubmit, formState: { errors } } = useForm();

  useEffect(() => {
    fetchUsers();
  }, []);

  const fetchUsers = async () => {
    try {
      const response = await axios.get(`/api/users/organization/${user.organizationId}`);
      setUsers(response.data.filter(u => u.role === 'MANAGER' || u.role === 'TEAM_LEAD'));
    } catch (error) {
      console.error('Failed to fetch users:', error);
    }
  };

  const onSubmit = async (data) => {
    setLoading(true);
    try {
      const departmentData = {
        ...data,
        organizationId: user.organizationId
      };
      
      const response = await axios.post('/api/departments', departmentData);
      toast.success('Department created successfully');
      navigate(`/departments/${response.data.id}`);
    } catch (error) {
      toast.error('Failed to create department');
      console.error(error);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="max-w-2xl mx-auto space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-gray-900">Create Department</h1>
        <p className="mt-1 text-sm text-gray-600">
          Add a new department to your organization
        </p>
      </div>

      <div className="card">
        <form onSubmit={handleSubmit(onSubmit)} className="space-y-6">
          <div>
            <label htmlFor="name" className="block text-sm font-medium text-gray-700">
              Department Name *
            </label>
            <input
              {...register('name', { required: 'Department name is required' })}
              type="text"
              className={`input-field ${errors.name ? 'border-red-500' : ''}`}
              placeholder="Enter department name"
            />
            {errors.name && (
              <p className="mt-1 text-sm text-red-600">{errors.name.message}</p>
            )}
          </div>

          <div>
            <label htmlFor="description" className="block text-sm font-medium text-gray-700">
              Description
            </label>
            <textarea
              {...register('description')}
              rows={3}
              className="input-field"
              placeholder="Enter department description"
            />
          </div>

          <div>
            <label htmlFor="managerId" className="block text-sm font-medium text-gray-700">
              Department Manager
            </label>
            <select {...register('managerId')} className="input-field">
              <option value="">Select manager (optional)</option>
              {users.map((userItem) => (
                <option key={userItem.id} value={userItem.id}>
                  {userItem.firstName} {userItem.lastName} - {userItem.role.replace('_', ' ')}
                </option>
              ))}
            </select>
            <p className="mt-1 text-sm text-gray-500">
              Assign a manager to oversee this department
            </p>
          </div>

          <div className="flex justify-end space-x-3">
            <button
              type="button"
              onClick={() => navigate('/departments')}
              className="btn-secondary"
            >
              Cancel
            </button>
            <button
              type="submit"
              disabled={loading}
              className="btn-primary disabled:opacity-50"
            >
              {loading ? 'Creating...' : 'Create Department'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default CreateDepartment;
