import { Paper, Typography } from '@mui/material';

export function CompanySettingsPage() {
  return (
    <Paper sx={{ p: 3 }}>
      <Typography variant="h5">Company Settings</Typography>
      <Typography>Manage company profile, users, and tenant settings.</Typography>
    </Paper>
  );
}

