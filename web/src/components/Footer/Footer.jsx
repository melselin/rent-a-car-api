import React from "react";
import { Container } from "reactstrap";
import { Link } from "react-router-dom";
import { useTranslation } from "react-i18next";
import "./footer.css";

const Footer = () => {
  const { t } = useTranslation("global");
  return (
    <footer className="footer">
      <Container>
        <div className="logo footer__logo">
          <Link to="/home" className="d-flex align-items-center gap-2"><i className="ri-car-line"></i><span>2GO <br /> Cars</span></Link>
        </div>
        <p className="footer__logo-content">{t("footer.Content")}</p>
        <div className="footer__bottom"><p className="section__description text-center pt-4">{t("app.made")}</p></div>
      </Container>
    </footer>
  );
};

export default Footer;
