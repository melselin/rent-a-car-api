import "bootstrap/dist/css/bootstrap.min.css";
import "slick-carousel/slick/slick.css";
import "react-toastify/dist/ReactToastify.css";
import "@fontsource/source-sans-pro/latin-400.css";
import "@fontsource/source-sans-pro/latin-600.css";
import "@fontsource/source-sans-pro/latin-700.css";
import "@fontsource/source-sans-pro/latin-ext-400.css";
import "@fontsource/source-sans-pro/latin-ext-600.css";
import "remixicon/fonts/remixicon.css";
import "./index.css";
import React from "react";
import ReactDOM from "react-dom/client";
import { HashRouter, Navigate, Route, Routes } from "react-router-dom";
import { Provider } from "react-redux";
import { ToastContainer } from "react-toastify";
import { initReactI18next } from "react-i18next";
import i18next from "i18next";
import en from "./locales/en/global.json";
import fr from "./locales/fr/global.json";
import tr from "./locales/tr/global.json";
import { store } from "./store/store";
import Layout from "./components/Layout/Layout";
import Account from "./pages/Account/Account";
import CarDetails from "./pages/CarDetails/CarDetails";
import CarListing from "./pages/CarListing/CarListing";
import Home from "./pages/Home/Home";
import OrderComplete from "./pages/OrderComplete/OrderComplete";
import RentableCars from "./pages/RentableCars/RentableCars";
import Rentals from "./pages/Rentals/Rentals";
import Reservation from "./pages/Reservation/Reservation";
import "./polish.css";

const wanted = new URLSearchParams(location.search).get("lang") ?? navigator.language.slice(0, 2);
i18next.use(initReactI18next).init({
  interpolation: { escapeValue: false },
  lng: ["en", "fr", "tr"].includes(wanted) ? wanted : "en",
  fallbackLng: "en",
  resources: { en: { global: en }, fr: { global: fr }, tr: { global: tr } },
});

ReactDOM.createRoot(document.getElementById("root")).render(
  <Provider store={store}>
    <HashRouter>
      <Routes>
        <Route element={<Layout />}>
          <Route path="/home" element={<Home />} />
          <Route path="/cars" element={<CarListing />} />
          <Route path="/cars/:id" element={<CarDetails />} />
          <Route path="/rentable-cars" element={<RentableCars />} />
          <Route path="/reservation/:id" element={<Reservation />} />
          <Route path="/order-complete" element={<OrderComplete />} />
          <Route path="/rentals" element={<Rentals />} />
          <Route path="/account" element={<Account />} />
          <Route path="*" element={<Navigate to="/home" replace />} />
        </Route>
      </Routes>
    </HashRouter>
    <ToastContainer position="top-right" autoClose={5000} />
  </Provider>
);
