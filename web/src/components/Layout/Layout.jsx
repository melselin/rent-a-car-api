import React, { useEffect } from "react";
import { Outlet, useLocation } from "react-router-dom";
import { useTranslation } from "react-i18next";
import { MOCKUP } from "../../api/client";
import Header from "../Header/Header";
import Footer from "../Footer/Footer";
import Ribbon from "../Ribbon";

const Layout = () => {
  const { pathname } = useLocation();
  const { i18n } = useTranslation();
  useEffect(() => { window.scrollTo(0, 0); }, [pathname]);
  useEffect(() => { document.documentElement.lang = i18n.language; }, [i18n.language]);
  return (
    <>
      {MOCKUP && <Ribbon />}
      <Header />
      <main><Outlet /></main>
      <Footer />
    </>
  );
};

export default Layout;
