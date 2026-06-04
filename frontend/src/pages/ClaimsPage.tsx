import { Paper, Typography } from '@mui/material';

export function ClaimsPage() {
  return (
    <Paper sx={{ p: 3 }}>
      <Typography variant="h5">Claims</Typography>
      <Typography>Doctor submissions and approval queue are shown here.</Typography>
    </Paper>
  );
}

