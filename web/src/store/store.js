import { configureStore } from "@reduxjs/toolkit";
import { authSlice } from "./authSlice";
import { rentalSlice } from "./rentalSlice";

export const store = configureStore({ reducer: { auth: authSlice.reducer, rental: rentalSlice.reducer } });

// a reload keeps both, closing the tab forgets them
store.subscribe(() => {
  const { auth, rental } = store.getState();
  sessionStorage.setItem("dates", JSON.stringify(rental));
  if (auth.token) sessionStorage.setItem("token", auth.token);
  else sessionStorage.removeItem("token");
});
