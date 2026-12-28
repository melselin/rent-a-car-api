import React, { useEffect, useState } from "react";
import { useTranslation } from "react-i18next";
import { useSelector } from "react-redux";
import { Navigate } from "react-router-dom";
import { Container } from "reactstrap";
import { toast } from "react-toastify";
import { cancelRental, explain, getRentals, MOCKUP } from "../../api/client";
import Helmet from "../../components/Helmet/Helmet";
import CommonSection from "../../components/CommonSection/CommonSection";
import { euros } from "../../cars";
import { isoDay, showDay } from "../../dates";
import "./rentals.css";

function Rentals() {
  const { t, i18n } = useTranslation("global");
  const signedIn = useSelector((store) => store.auth.token) || MOCKUP;
  const [rentals, setRentals] = useState(null);

  const load = () => getRentals().then(setRentals).catch((error) => toast.error(explain(error, t)));
  useEffect(() => { if (signedIn) load(); }, []); // eslint-disable-line react-hooks/exhaustive-deps
  if (!signedIn) return <Navigate to="/account" state={{ back: "/rentals" }} />;

  const cancel = (id) => cancelRental(id).then(load).catch((error) => toast.error(explain(error, t, "app.tooLate")));

  return (
    <Helmet title={t("app.myRentals")}>
      <CommonSection title={t("app.myRentals")} />
      <Container className="mb-5">
        {rentals?.length === 0 && <p className="text-center">{t("app.noRentals")}</p>}
        <ul className="rentals">
          {rentals?.map((rental) => (
            <li key={rental.id} className={rental.cancelled ? "cancelled" : ""}>
              <h4>{rental.car}</h4>
              <span>{showDay(rental.startDate, i18n.language)} – {showDay(rental.endDate, i18n.language)}</span>
              <b>{euros(rental.totalPrice, i18n.language)}</b>
              {rental.cancelled ? <em>{t("app.cancelled")}</em>
                : rental.startDate > isoDay() && <button type="button" onClick={() => cancel(rental.id)}>{t("app.cancel")}</button>}
            </li>
          ))}
        </ul>
      </Container>
    </Helmet>
  );
}

export default Rentals;
