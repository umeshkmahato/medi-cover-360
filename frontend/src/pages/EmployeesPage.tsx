import { Button, Paper, Stack, TextField, Typography } from '@mui/material';
import { useEffect, useState } from 'react';
import { apiClient } from '../api/client';

type Employee = { id: string; fullName: string; insuranceId: string; packageName: string; remainingCoverage: number };

export function EmployeesPage() {
  const [employees, setEmployees] = useState<Employee[]>([]);

  useEffect(() => {
    apiClient.get('/employees').then((r) => setEmployees(r.data));
  }, []);

  return (
    <Stack spacing={2}>
      <Typography variant="h5">Employees</Typography>
      <Paper sx={{ p: 2 }}>
        <Stack spacing={2} direction={{ xs: 'column', md: 'row' }}>
          <TextField label="Employee ID" />
          <TextField label="First Name" />
          <TextField label="Last Name" />
          <Button variant="contained">Add Employee</Button>
        </Stack>
      </Paper>
      {employees.map((e) => (
        <Paper key={e.id} sx={{ p: 2 }}>
          <Typography>{e.fullName} - {e.insuranceId} - {e.packageName} - {e.remainingCoverage}</Typography>
        </Paper>
      ))}
    </Stack>
  );
}

