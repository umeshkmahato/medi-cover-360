import { createSlice, PayloadAction } from '@reduxjs/toolkit';

type AuthState = {
  accessToken: string | null;
  refreshToken: string | null;
  role: string | null;
};

const initialState: AuthState = {
  accessToken: localStorage.getItem('accessToken'),
  refreshToken: localStorage.getItem('refreshToken'),
  role: localStorage.getItem('role')
};

const authSlice = createSlice({
  name: 'auth',
  initialState,
  reducers: {
    setAuth(state, action: PayloadAction<AuthState>) {
      state.accessToken = action.payload.accessToken;
      state.refreshToken = action.payload.refreshToken;
      state.role = action.payload.role;
      localStorage.setItem('accessToken', action.payload.accessToken ?? '');
      localStorage.setItem('refreshToken', action.payload.refreshToken ?? '');
      localStorage.setItem('role', action.payload.role ?? '');
    },
    clearAuth(state) {
      state.accessToken = null;
      state.refreshToken = null;
      state.role = null;
      localStorage.removeItem('accessToken');
      localStorage.removeItem('refreshToken');
      localStorage.removeItem('role');
    }
  }
});

export const { setAuth, clearAuth } = authSlice.actions;
export default authSlice.reducer;

