import { createTheme } from '@mui/material';

export function buildTheme(mode: 'light' | 'dark') {
  return createTheme({
    palette: {
      mode,
      primary: {
        main: '#1976d2'
      }
    }
  });
}

