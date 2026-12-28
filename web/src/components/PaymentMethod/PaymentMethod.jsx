import React, { useState } from "react";
import { useTranslation } from "react-i18next";
import { useSelector } from "react-redux";
import { useLocation, useNavigate } from "react-router-dom";
import { toast } from "react-toastify";
import { book, explain, MOCKUP } from "../../api/client";
import "./payment-method.css";

/** Customers pay by card at the desk, so the website never asks for a card number. */
const PaymentMethod = ({ car }) => {
  const { t } = useTranslation("global");
  const { from, to } = useSelector((store) => store.rental);
  const signedIn = useSelector((store) => store.auth.token) || MOCKUP;
  const [sending, setSending] = useState(false);
  const navigate = useNavigate();
  const { pathname } = useLocation();

  const rent = async () => {
    setSending(true);
    try {
      const rental = await book({ carId: car.id, startDate: from, endDate: to });
      navigate("/order-complete", { state: { rental, car } });
    } catch (error) {
      setSending(false);
      toast.error(explain(error, t));
    }
  };

  return (
    <>
      <div className="payment mt-3 d-flex flex-column align-items-end gap-3">
        <label className="d-flex align-items-center gap-2"><input type="radio" name="pay" defaultChecked /> {t("app.payPick")}</label>
        <label className="d-flex align-items-center gap-2"><input type="radio" name="pay" /> {t("app.payReturn")}</label>
      </div>
      <div className="payment d-flex align-items-center justify-content-end mt-4">
        {signedIn
          ? <button type="button" onClick={rent} disabled={sending}>{t("app.rentNow")}</button>
          : <button type="button" onClick={() => navigate("/account", { state: { back: pathname } })}>{t("app.signInToRent")}</button>}
      </div>
    </>
  );
};

export default PaymentMethod;
