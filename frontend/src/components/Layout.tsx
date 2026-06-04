import { Alert, AppBar, Box, Button, Chip, Container, Stack, Toolbar, Typography } from '@mui/material';
import { Link, Outlet, useNavigate } from 'react-router-dom';
import { useDispatch } from 'react-redux';
import { clearAuth } from '../slices/authSlice';
import { appDisplayName, appProfilePresentation } from '../config/appProfile';

export function Layout() {
  const dispatch = useDispatch();
  const navigate = useNavigate();

  const logout = () => {
    dispatch(clearAuth());
    navigate('/login');
  };

  return (
    <Box>
      <AppBar position="static">
        <Toolbar>
          <Stack direction="row" spacing={1.5} alignItems="center" sx={{ flexGrow: 1 }}>
            <Typography variant="h6">{appDisplayName}</Typography>
            <Chip
              label={appProfilePresentation.label}
              color={appProfilePresentation.chipColor}
              size="small"
              variant="filled"
            />
          </Stack>
          <Button color="inherit" component={Link} to="/dashboard">Dashboard</Button>
          <Button color="inherit" component={Link} to="/employees">Employees</Button>
          <Button color="inherit" component={Link} to="/packages">Packages</Button>
          <Button color="inherit" component={Link} to="/claims">Claims</Button>
          <Button color="inherit" onClick={logout}>Logout</Button>
        </Toolbar>
      </AppBar>
      {appProfilePresentation.showBanner && (
        <Alert severity={appProfilePresentation.bannerColor} square>
          {appProfilePresentation.description}
        </Alert>
      )}
      <Container sx={{ mt: 3 }}>
        <Outlet />
      </Container>
    </Box>
  );
}

