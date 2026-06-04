import { Paper, Typography } from '@mui/material';

export function EmployeeDetailsPage() {
  return (
    <Paper sx={{ p: 3 }}>
      <Typography variant="h5">Employee Details</Typography>
      <Typography>Profile, emergency address and history are shown here.</Typography>
    </Paper>
  );
}

