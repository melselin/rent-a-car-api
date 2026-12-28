import { createSlice } from "@reduxjs/toolkit";

export const authSlice = createSlice({
  name: "auth",
  initialState: { token: sessionStorage.getItem("token") },
  reducers: {
    signedIn: (state, { payload }) => { state.token = payload; },
    signedOut: (state) => { state.token = null; },
  },
});
export const { signedIn, signedOut } = authSlice.actions;
