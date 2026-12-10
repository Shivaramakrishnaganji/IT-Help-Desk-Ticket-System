import { useState } from 'react';
import { api, setToken } from '../api/client';

export default function LoginPage({ onLoginSuccess }) {
  const [mode, setMode] = useState('login');
  const [userCode, setUserCode] = useState('');
  const [password, setPassword] = useState('');
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [department, setDepartment] = useState('Engineering');
  const [designation, setDesignation] = useState('');
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');
  const [loading, setLoading] = useState(false);

  async function handleSubmit(e) {
    e.preventDefault();
    setError('');
    setNotice('');
    setLoading(true);

    try {
      if (mode === 'login') {
        const data = await api.login(userCode.trim(), password);
        setToken(data.accessToken);
        onLoginSuccess(data.user);
      } else {
        await api.registerEmployee({
          userCode: userCode.trim(),
          name: name.trim(),
          email: email.trim(),
          password,
          department: department.trim(),
          designation: designation.trim(),
        });
        setNotice('Registration successful! You can now log in.');
        setMode('login');
        setPassword('');
      }
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="auth-wrapper">
      <div className="card auth-card">
        <div className="tabs">
          <button
            type="button"
            className={mode === 'login' ? 'tab active' : 'tab'}
            onClick={() => {
              setMode('login');
              setError('');
            }}
          >
            Login
          </button>
          <button
            type="button"
            className={mode === 'register' ? 'tab active' : 'tab'}
            onClick={() => {
              setMode('register');
              setError('');
              setNotice('');
            }}
          >
            Register Employee
          </button>
        </div>

        <h2>{mode === 'login' ? 'Sign in to Help Desk' : 'Create Employee Account'}</h2>

        {error && <div className="alert error">{error}</div>}
        {notice && <div className="alert success">{notice}</div>}

        <form onSubmit={handleSubmit} className="form">
          <label>
            User Code
            <input
              type="text"
              placeholder="e.g. E101 or A101"
              value={userCode}
              onChange={(e) => setUserCode(e.target.value)}
              required
            />
          </label>

          {mode === 'register' && (
            <>
              <label>
                Full Name
                <input
                  type="text"
                  placeholder="Enter your name"
                  value={name}
                  onChange={(e) => setName(e.target.value)}
                  required
                />
              </label>
              <label>
                Email
                <input
                  type="email"
                  placeholder="you@company.com"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  required
                />
              </label>
              <div className="form-row">
                <label>
                  Department
                  <input
                    type="text"
                    value={department}
                    onChange={(e) => setDepartment(e.target.value)}
                  />
                </label>
                <label>
                  Designation
                  <input
                    type="text"
                    placeholder="Optional"
                    value={designation}
                    onChange={(e) => setDesignation(e.target.value)}
                  />
                </label>
              </div>
            </>
          )}

          <label>
            Password
            <input
              type="password"
              placeholder={mode === 'register' ? 'Minimum 6 characters' : 'Enter password'}
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              required
            />
          </label>

          <button type="submit" className="btn primary" disabled={loading}>
            {loading ? 'Please wait...' : mode === 'login' ? 'Login' : 'Register'}
          </button>
        </form>

        {mode === 'login' && (
          <p className="hint">
            Default dev accounts: Employee <code>E101</code> / <code>1234</code> &nbsp;|&nbsp; Admin{' '}
            <code>A101</code> / <code>admin123</code>
          </p>
        )}
      </div>
    </div>
  );
}
