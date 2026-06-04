import { Grid, Paper, Typography } from '@mui/material';

const widgets = [
  { title: 'Total Employees', value: '0' },
  { title: 'Active Packages', value: '0' },
  { title: 'Pending Claims', value: '0' },
  { title: 'Approved Claims', value: '0' },
  { title: 'Coverage Utilization', value: '0%' }
];

export function DashboardPage() {
  return (
    <Grid container spacing={2}>
      {widgets.map((w) => (
        <Grid item xs={12} md={4} key={w.title}>
          <Paper sx={{ p: 3 }}>
            <Typography variant="subtitle2">{w.title}</Typography>
            <Typography variant="h4">{w.value}</Typography>
          </Paper>
        </Grid>
      ))}
    </Grid>
  );
}

