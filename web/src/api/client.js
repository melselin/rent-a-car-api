import axios from "axios";
import { mockup } from "./mockup";
import { signedOut } from "../store/authSlice";
import { store } from "../store/store";

// `npm run mockup` answers every request inside the browser, without a server.
export const MOCKUP = import.meta.env.MODE === "mockup";

const client = axios.create({ baseURL: "/api", ...(MOCKUP && { adapter: mockup }) });

client.interceptors.request.use((config) => {
  const { token } = store.getState().auth;
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

// a token lasts two hours: after that the API says 401, and the customer signs in again
client.interceptors.response.use(undefined, (error) => {
  if (error.response?.status === 401) store.dispatch(signedOut());
  return Promise.reject(error);
});

export const searchCars = (dates) => client.get("/cars", { params: { size: 100, ...dates } }).then((r) => r.data.items);
export const getCar = (id) => client.get(`/cars/${id}`).then((r) => r.data);
export const book = (rental) => client.post("/rentals", rental).then((r) => r.data);
export const getRentals = () => client.get("/rentals", { params: { size: 100 } }).then((r) => r.data.items);
export const cancelRental = (id) => client.delete(`/rentals/${id}`);
export const register = (customer) => client.post("/auth/register", customer).then((r) => r.data.token);
export const signIn = (login) => client.post("/auth/login", login).then((r) => r.data.token);

/** What to tell the customer when the API says no. */
export function explain(error, t, conflict = "app.taken") {
  const { status, data } = error.response ?? {};
  if (status === 409) return t(conflict);
  if (status === 401) return data?.detail ?? t("app.signInFirst");
  if (data?.fields) return Object.entries(data.fields).map(([name, problem]) => `${t(`app.${name}`, name)}: ${problem}`).join("\n");
  return data?.detail ?? t("app.noAnswer");
}
