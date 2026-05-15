import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { Toaster } from 'react-hot-toast';
import { AuthProvider } from './contexts/AuthContext';
import ProtectedRoute from './components/ProtectedRoute';
import RoleBasedRoute from './components/RoleBasedRoute';

// Layout Components
import Layout from './components/Layout';
import AuthLayout from './components/AuthLayout';

// Auth Pages
import Login from './pages/auth/Login';

// Dashboard Pages
import SuperAdminDashboard from './pages/dashboard/SuperAdminDashboard';
import OrganizationAdminDashboard from './pages/dashboard/OrganizationAdminDashboard';
import ManagerDashboard from './pages/dashboard/ManagerDashboard';
import EmployeeDashboard from './pages/dashboard/EmployeeDashboard';

// Organization Management
import OrganizationList from './pages/organizations/OrganizationList';
import OrganizationDetails from './pages/organizations/OrganizationDetails';
import CreateOrganization from './pages/organizations/CreateOrganization';

// User Management
import UserList from './pages/users/UserList';
import CreateUser from './pages/users/CreateUser';
import UserDetails from './pages/users/UserDetails';

// Department Management
import DepartmentList from './pages/departments/DepartmentList';
import CreateDepartment from './pages/departments/CreateDepartment';

// Project Management
import ProjectList from './pages/projects/ProjectList';
import ProjectDetails from './pages/projects/ProjectDetails';
import CreateProject from './pages/projects/CreateProject';

// Task Management
import TaskList from './pages/tasks/TaskList';
import TaskDetails from './pages/tasks/TaskDetails';
import CreateTask from './pages/tasks/CreateTask';
import KanbanBoard from './pages/tasks/KanbanBoard';

// Job Management
import JobList from './pages/jobs/JobList';
import JobDetails from './pages/jobs/JobDetails';
import CreateJob from './pages/jobs/CreateJob';

// Profile
import Profile from './pages/profile/Profile';

// Not Found
import NotFound from './pages/NotFound';

function App() {
  return (
    <AuthProvider>
      <Router>
        <div className="App">
          <Routes>
            {/* Public Routes */}
            <Route path="/login" element={<AuthLayout><Login /></AuthLayout>} />
            
            {/* Protected Routes */}
            <Route path="/" element={<ProtectedRoute><Layout /></ProtectedRoute>}>
              <Route index element={<Navigate to="/dashboard" replace />} />
              
              {/* Dashboard Routes */}
              <Route path="dashboard" element={
                <RoleBasedRoute roles={['SUPER_ADMIN']}>
                  <SuperAdminDashboard />
                </RoleBasedRoute>
              } />
              <Route path="dashboard" element={
                <RoleBasedRoute roles={['ORGANIZATION_ADMIN']}>
                  <OrganizationAdminDashboard />
                </RoleBasedRoute>
              } />
              <Route path="dashboard" element={
                <RoleBasedRoute roles={['MANAGER', 'TEAM_LEAD']}>
                  <ManagerDashboard />
                </RoleBasedRoute>
              } />
              <Route path="dashboard" element={
                <RoleBasedRoute roles={['EMPLOYEE']}>
                  <EmployeeDashboard />
                </RoleBasedRoute>
              } />
              
              {/* Organization Management - Super Admin only */}
              <Route path="organizations" element={
                <RoleBasedRoute roles={['SUPER_ADMIN']}>
                  <OrganizationList />
                </RoleBasedRoute>
              } />
              <Route path="organizations/new" element={
                <RoleBasedRoute roles={['SUPER_ADMIN']}>
                  <CreateOrganization />
                </RoleBasedRoute>
              } />
              <Route path="organizations/:id" element={
                <RoleBasedRoute roles={['SUPER_ADMIN', 'ORGANIZATION_ADMIN']}>
                  <OrganizationDetails />
                </RoleBasedRoute>
              } />
              
              {/* User Management */}
              <Route path="users" element={
                <RoleBasedRoute roles={['SUPER_ADMIN', 'ORGANIZATION_ADMIN']}>
                  <UserList />
                </RoleBasedRoute>
              } />
              <Route path="users/new" element={
                <RoleBasedRoute roles={['SUPER_ADMIN', 'ORGANIZATION_ADMIN']}>
                  <CreateUser />
                </RoleBasedRoute>
              } />
              <Route path="users/:id" element={
                <RoleBasedRoute roles={['SUPER_ADMIN', 'ORGANIZATION_ADMIN']}>
                  <UserDetails />
                </RoleBasedRoute>
              } />
              
              {/* Department Management */}
              <Route path="departments" element={
                <RoleBasedRoute roles={['SUPER_ADMIN', 'ORGANIZATION_ADMIN']}>
                  <DepartmentList />
                </RoleBasedRoute>
              } />
              <Route path="departments/new" element={
                <RoleBasedRoute roles={['SUPER_ADMIN', 'ORGANIZATION_ADMIN']}>
                  <CreateDepartment />
                </RoleBasedRoute>
              } />
              
              {/* Project Management */}
              <Route path="projects" element={
                <RoleBasedRoute roles={['SUPER_ADMIN', 'ORGANIZATION_ADMIN', 'MANAGER', 'TEAM_LEAD', 'EMPLOYEE']}>
                  <ProjectList />
                </RoleBasedRoute>
              } />
              <Route path="projects/new" element={
                <RoleBasedRoute roles={['SUPER_ADMIN', 'ORGANIZATION_ADMIN', 'MANAGER', 'TEAM_LEAD']}>
                  <CreateProject />
                </RoleBasedRoute>
              } />
              <Route path="projects/:id" element={
                <RoleBasedRoute roles={['SUPER_ADMIN', 'ORGANIZATION_ADMIN', 'MANAGER', 'TEAM_LEAD', 'EMPLOYEE']}>
                  <ProjectDetails />
                </RoleBasedRoute>
              } />
              
              {/* Task Management */}
              <Route path="tasks" element={
                <RoleBasedRoute roles={['SUPER_ADMIN', 'ORGANIZATION_ADMIN', 'MANAGER', 'TEAM_LEAD', 'EMPLOYEE']}>
                  <TaskList />
                </RoleBasedRoute>
              } />
              <Route path="tasks/new" element={
                <RoleBasedRoute roles={['SUPER_ADMIN', 'ORGANIZATION_ADMIN', 'MANAGER', 'TEAM_LEAD']}>
                  <CreateTask />
                </RoleBasedRoute>
              } />
              <Route path="tasks/:id" element={
                <RoleBasedRoute roles={['SUPER_ADMIN', 'ORGANIZATION_ADMIN', 'MANAGER', 'TEAM_LEAD', 'EMPLOYEE']}>
                  <TaskDetails />
                </RoleBasedRoute>
              } />
              <Route path="kanban" element={
                <RoleBasedRoute roles={['SUPER_ADMIN', 'ORGANIZATION_ADMIN', 'MANAGER', 'TEAM_LEAD', 'EMPLOYEE']}>
                  <KanbanBoard />
                </RoleBasedRoute>
              } />
              
              {/* Job Management */}
              <Route path="jobs" element={
                <RoleBasedRoute roles={['SUPER_ADMIN', 'ORGANIZATION_ADMIN', 'MANAGER', 'TEAM_LEAD', 'EMPLOYEE']}>
                  <JobList />
                </RoleBasedRoute>
              } />
              <Route path="jobs/new" element={
                <RoleBasedRoute roles={['SUPER_ADMIN', 'ORGANIZATION_ADMIN', 'MANAGER', 'TEAM_LEAD']}>
                  <CreateJob />
                </RoleBasedRoute>
              } />
              <Route path="jobs/:id" element={
                <RoleBasedRoute roles={['SUPER_ADMIN', 'ORGANIZATION_ADMIN', 'MANAGER', 'TEAM_LEAD', 'EMPLOYEE']}>
                  <JobDetails />
                </RoleBasedRoute>
              } />
              
              {/* Profile */}
              <Route path="profile" element={<Profile />} />
            </Route>
            
            {/* 404 Route */}
            <Route path="*" element={<NotFound />} />
          </Routes>
          
          <Toaster
            position="top-right"
            toastOptions={{
              duration: 4000,
              style: {
                background: '#363636',
                color: '#fff',
              },
            }}
          />
        </div>
      </Router>
    </AuthProvider>
  );
}

export default App;
