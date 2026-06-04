import { Button, Paper, Stack, TextField, Typography } from '@mui/material';

export function PackagesPage() {
  return (
    <Stack spacing={2}>
      <Typography variant="h5">Insurance Packages</Typography>
      <Paper sx={{ p: 2 }}>
        <Stack spacing={2} direction={{ xs: 'column', md: 'row' }}>
          <TextField label="Package Name" />
          <TextField label="Coverage" />
          <Button variant="contained">Create Package</Button>
        </Stack>
      </Paper>
    </Stack>
  );
}

