import React from 'react';
import ReactDOM from 'react-dom/client';
import { BrowserRouter } from 'react-router-dom';
import { Provider } from 'react-redux';
import { CssBaseline } from '@mui/material';
import { ThemeProvider } from '@mui/material/styles';
import { store } from './store';
import { App } from './App';
import { appDisplayName } from './config/appProfile';
import { buildTheme } from './theme';

const preferredMode = (localStorage.getItem('themeMode') as 'light' | 'dark' | null)
  ?? (window.matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light');

document.title = appDisplayName;

ReactDOM.createRoot(document.getElementById('root')!).render(
  <React.StrictMode>
    <Provider store={store}>
      <ThemeProvider theme={buildTheme(preferredMode)}>
        <BrowserRouter>
          <CssBaseline />
          <App />
        </BrowserRouter>
      </ThemeProvider>
    </Provider>
  </React.StrictMode>
);

