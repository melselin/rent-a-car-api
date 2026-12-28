import React, { useState } from "react";
import { Container, Row, Col, Dropdown, DropdownToggle, DropdownMenu, DropdownItem } from "reactstrap";
import { Link, NavLink } from "react-router-dom";
import { useDispatch, useSelector } from "react-redux";
import { useTranslation } from "react-i18next";
import { MOCKUP } from "../../api/client";
import { signedOut } from "../../store/authSlice";
import logo from "../../assets/img/logo.webp";
import "./header.css";

const Header = () => {
  const { t, i18n } = useTranslation("global");
  const [languagesOpen, setLanguagesOpen] = useState(false);
  const [menuOpen, setMenuOpen] = useState(false);
  const signedIn = Boolean(useSelector((store) => store.auth.token));
  const dispatch = useDispatch();

  const links = [
    { path: "/home", name: t("header.Home") },
    { path: "/cars", name: t("header.Cars") },
    ...(signedIn || MOCKUP ? [{ path: "/rentals", name: t("app.myRentals") }] : []),
  ];

  return (
    <header className="header">
      <div className="header__top">
        <Container>
          <Row>
            <Col className="header-vertical-align-start" xs="6">
              <Link to="/home"><img src={logo} alt="2GO" className="logo" /></Link>
            </Col>
            <Col className="header-vertical-align-end" xs="6">
              <div className="header__top__right d-flex align-items-center justify-content-end gap-3">
                {MOCKUP && <span className="d-flex align-items-center gap-1"><i className="ri-user-line"></i> {t("app.guest")}</span>}
                {!MOCKUP && !signedIn && <Link to="/account" className="d-flex align-items-center gap-1"><i className="ri-login-circle-line"></i> {t("app.signIn")}</Link>}
                {signedIn && <Link to="/home" onClick={() => dispatch(signedOut())} className="d-flex align-items-center gap-1"><i className="ri-logout-circle-line"></i> {t("app.signOut")}</Link>}
                <Dropdown isOpen={languagesOpen} toggle={() => setLanguagesOpen(!languagesOpen)}>
                  <DropdownToggle className="dropdown-button">{i18n.language.toUpperCase()} <i className="ri-global-line"></i></DropdownToggle>
                  <DropdownMenu end>
                    {["en", "fr", "tr"].map((language) => (
                      <DropdownItem key={language} onClick={() => i18n.changeLanguage(language)}>{language.toUpperCase()}</DropdownItem>
                    ))}
                  </DropdownMenu>
                </Dropdown>
              </div>
            </Col>
          </Row>
        </Container>
      </div>

      <div className="main__navbar">
        <Container>
          <div className="navigation__wrapper d-flex align-items-center justify-content-between">
            <span className="mobile__menu">
              <button type="button" className="menu-btn" aria-label="Menu" aria-expanded={menuOpen} onClick={() => setMenuOpen(true)}><i className="ri-menu-line"></i></button>
            </span>
            <nav className={`navigation ${menuOpen ? "menu__active" : ""}`} onClick={() => setMenuOpen(false)}>
              <div className="menu">
                {links.map(({ path, name }) => (
                  <NavLink to={path} key={path} className={({ isActive }) => (isActive ? "nav__active nav__item" : "nav__item")}>{name}</NavLink>
                ))}
              </div>
            </nav>
          </div>
        </Container>
      </div>
    </header>
  );
};

export default Header;
