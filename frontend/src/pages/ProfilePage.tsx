import { Paper, Typography } from '@mui/material';

export function ProfilePage() {
  return (
    <Paper sx={{ p: 3 }}>
      <Typography variant="h5">Profile</Typography>
      <Typography>Manage account details and password.</Typography>
    </Paper>
  );
}

