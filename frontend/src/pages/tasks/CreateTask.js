import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import axios from 'axios';
import { useAuth } from '../../contexts/AuthContext';
import toast from 'react-hot-toast';

const CreateTask = () => {
  const navigate = useNavigate();
  const { user } = useAuth();
  const [loading, setLoading] = useState(false);
  const [projects, setProjects] = useState([]);
  const [users, setUsers] = useState([]);

  const { register, handleSubmit, formState: { errors } } = useForm();

  useEffect(() => {
    fetchProjects();
    fetchUsers();
  }, []);

  const fetchProjects = async () => {
    try {
      let url;
      if (user.role === 'SUPER_ADMIN') {
        url = '/api/projects/organization/all';
      } else {
        url = `/api/projects/organization/${user.organizationId}`;
      }
      
      const response = await axios.get(url);
      setProjects(response.data);
    } catch (error) {
      console.error('Failed to fetch projects:', error);
    }
  };

  const fetchUsers = async () => {
    try {
      const response = await axios.get(`/api/users/organization/${user.organizationId}`);
      setUsers(response.data.filter(u => u.role === 'EMPLOYEE' || u.role === 'MANAGER' || u.role === 'TEAM_LEAD'));
    } catch (error) {
      console.error('Failed to fetch users:', error);
    }
  };

  const onSubmit = async (data) => {
    setLoading(true);
    try {
      const taskData = {
        ...data,
        organizationId: user.organizationId,
        reporterId: user.id
      };
      
      const response = await axios.post('/api/tasks', taskData);
      toast.success('Task created successfully');
      navigate(`/tasks/${response.data.id}`);
    } catch (error) {
      toast.error('Failed to create task');
      console.error(error);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="max-w-2xl mx-auto space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-gray-900">Create Task</h1>
        <p className="mt-1 text-sm text-gray-600">
          Create a new task and assign it to team members
        </p>
      </div>

      <div className="card">
        <form onSubmit={handleSubmit(onSubmit)} className="space-y-6">
          <div className="grid grid-cols-1 gap-6 sm:grid-cols-2">
            <div className="sm:col-span-2">
              <label htmlFor="title" className="block text-sm font-medium text-gray-700">
                Task Title *
              </label>
              <input
                {...register('title', { required: 'Task title is required' })}
                type="text"
                className={`input-field ${errors.title ? 'border-red-500' : ''}`}
                placeholder="Enter task title"
              />
              {errors.title && (
                <p className="mt-1 text-sm text-red-600">{errors.title.message}</p>
              )}
            </div>

            <div className="sm:col-span-2">
              <label htmlFor="description" className="block text-sm font-medium text-gray-700">
                Description
              </label>
              <textarea
                {...register('description')}
                rows={4}
                className="input-field"
                placeholder="Enter task description"
              />
            </div>

            <div>
              <label htmlFor="projectId" className="block text-sm font-medium text-gray-700">
                Project *
              </label>
              <select
                {...register('projectId', { required: 'Project is required' })}
                className={`input-field ${errors.projectId ? 'border-red-500' : ''}`}
              >
                <option value="">Select project</option>
                {projects.map((project) => (
                  <option key={project.id} value={project.id}>
                    {project.name}
                  </option>
                ))}
              </select>
              {errors.projectId && (
                <p className="mt-1 text-sm text-red-600">{errors.projectId.message}</p>
              )}
            </div>

            <div>
              <label htmlFor="assigneeId" className="block text-sm font-medium text-gray-700">
                Assign To
              </label>
              <select {...register('assigneeId')} className="input-field">
                <option value="">Select assignee (optional)</option>
                {users.map((userItem) => (
                  <option key={userItem.id} value={userItem.id}>
                    {userItem.firstName} {userItem.lastName} - {userItem.role.replace('_', ' ')}
                  </option>
                ))}
              </select>
              <p className="mt-1 text-sm text-gray-500">
                Assign this task to a team member
              </p>
            </div>

            <div>
              <label htmlFor="priority" className="block text-sm font-medium text-gray-700">
                Priority
              </label>
              <select {...register('priority')} className="input-field">
                <option value="LOW">Low</option>
                <option value="MEDIUM">Medium</option>
                <option value="HIGH">High</option>
                <option value="URGENT">Urgent</option>
              </select>
            </div>

            <div>
              <label htmlFor="status" className="block text-sm font-medium text-gray-700">
                Status
              </label>
              <select {...register('status')} className="input-field">
                <option value="TODO">To Do</option>
                <option value="IN_PROGRESS">In Progress</option>
                <option value="COMPLETED">Completed</option>
              </select>
            </div>

            <div>
              <label htmlFor="estimatedHours" className="block text-sm font-medium text-gray-700">
                Estimated Hours
              </label>
              <input
                {...register('estimatedHours', {
                  valueAsNumber: true,
                  min: { value: 0, message: 'Hours must be positive' }
                })}
                type="number"
                step="0.5"
                min="0"
                className={`input-field ${errors.estimatedHours ? 'border-red-500' : ''}`}
                placeholder="8"
              />
              {errors.estimatedHours && (
                <p className="mt-1 text-sm text-red-600">{errors.estimatedHours.message}</p>
              )}
            </div>

            <div>
              <label htmlFor="dueDate" className="block text-sm font-medium text-gray-700">
                Due Date
              </label>
              <input
                {...register('dueDate')}
                type="date"
                className="input-field"
              />
            </div>

            <div>
              <label htmlFor="progress" className="block text-sm font-medium text-gray-700">
                Progress (%)
              </label>
              <input
                {...register('progress', {
                  valueAsNumber: true,
                  min: { value: 0, message: 'Progress must be between 0 and 100' },
                  max: { value: 100, message: 'Progress must be between 0 and 100' }
                })}
                type="number"
                min="0"
                max="100"
                className={`input-field ${errors.progress ? 'border-red-500' : ''}`}
                placeholder="0"
              />
              {errors.progress && (
                <p className="mt-1 text-sm text-red-600">{errors.progress.message}</p>
              )}
              <p className="mt-1 text-sm text-gray-500">
                Initial progress percentage (0-100)
              </p>
            </div>
          </div>

          <div className="flex justify-end space-x-3">
            <button
              type="button"
              onClick={() => navigate('/tasks')}
              className="btn-secondary"
            >
              Cancel
            </button>
            <button
              type="submit"
              disabled={loading}
              className="btn-primary disabled:opacity-50"
            >
              {loading ? 'Creating...' : 'Create Task'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default CreateTask;
