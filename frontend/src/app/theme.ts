import { createTheme } from '@mui/material/styles';

export const appTheme = createTheme({
  palette: {
    mode: 'light',
    primary: {
      main: '#004f9e',
    },
    secondary: {
      main: '#00695f',
    },
    background: {
      default: '#f5f7fa',
    },
  },
  shape: {
    borderRadius: 10,
  },
});
