import { createSlice } from "@reduxjs/toolkit";

const none = { from: "", to: "" };

/** The dates the customer is looking for. */
export const rentalSlice = createSlice({
  name: "rental",
  initialState: JSON.parse(sessionStorage.getItem("dates")) ?? none,
  reducers: {
    datesChosen: (_, { payload }) => payload,
    datesCleared: () => none,
  },
});
export const { datesChosen, datesCleared } = rentalSlice.actions;
