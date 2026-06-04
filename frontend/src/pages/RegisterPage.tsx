import { Box, Button, Paper, Stack, TextField, Typography } from '@mui/material';
import { FormEvent, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { apiClient } from '../api/client';

export function RegisterPage() {
  const navigate = useNavigate();
  const [payload, setPayload] = useState({
    companyName: '',
    registrationNumber: '',
    companyEmail: '',
    companyPhone: '',
    companyAddress: '',
    firstName: '',
    lastName: '',
    email: '',
    password: '',
    phone: ''
  });

  const onSubmit = async (e: FormEvent) => {
    e.preventDefault();
    await apiClient.post('/auth/register', payload);
    navigate('/login');
  };

  return (
    <Box display="flex" justifyContent="center" mt={6}>
      <Paper sx={{ p: 4, width: 700 }}>
        <Typography variant="h5" mb={2}>Register Company Admin</Typography>
        <form onSubmit={onSubmit}>
          <Stack spacing={2}>
            {Object.keys(payload).map((key) => (
              <TextField key={key} label={key} value={payload[key as keyof typeof payload]} onChange={(e) => setPayload({ ...payload, [key]: e.target.value })} />
            ))}
            <Button variant="contained" type="submit">Register</Button>
          </Stack>
        </form>
      </Paper>
    </Box>
  );
}

