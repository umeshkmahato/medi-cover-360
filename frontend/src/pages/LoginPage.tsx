import { Alert, Box, Button, Paper, Stack, TextField, Typography } from '@mui/material';
import { FormEvent, useState } from 'react';
import { useDispatch } from 'react-redux';
import { useNavigate, Link } from 'react-router-dom';
import { apiClient } from '../api/client';
import { setAuth } from '../slices/authSlice';

export function LoginPage() {
  const dispatch = useDispatch();
  const navigate = useNavigate();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');

  const onSubmit = async (e: FormEvent) => {
    e.preventDefault();
    try {
      const { data } = await apiClient.post('/auth/login', { email, password });
      dispatch(setAuth({ accessToken: data.accessToken, refreshToken: data.refreshToken, role: data.role }));
      localStorage.setItem('companyId', data.companyId ?? '');
      localStorage.setItem('userId', data.userId);
      navigate('/dashboard');
    } catch {
      setError('Login failed. Check credentials and approval status.');
    }
  };

  return (
    <Box display="flex" justifyContent="center" mt={10}>
      <Paper sx={{ p: 4, width: 420 }}>
        <Typography variant="h5" mb={2}>Login to MediCover360</Typography>
        {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}
        <form onSubmit={onSubmit}>
          <Stack spacing={2}>
            <TextField label="Email" value={email} onChange={(e) => setEmail(e.target.value)} fullWidth />
            <TextField label="Password" type="password" value={password} onChange={(e) => setPassword(e.target.value)} fullWidth />
            <Button type="submit" variant="contained">Login</Button>
            <Button component={Link} to="/register">Register Company</Button>
          </Stack>
        </form>
      </Paper>
    </Box>
  );
}

