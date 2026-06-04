import { Button, Paper, Stack, Typography } from '@mui/material';

export function HealthCardPage() {
  return (
    <Paper sx={{ p: 3 }}>
      <Stack spacing={2}>
        <Typography variant="h5">Health Card</Typography>
        <Typography>Generate, download, and share digital health card.</Typography>
        <Button variant="contained">Generate Card</Button>
      </Stack>
    </Paper>
  );
}

