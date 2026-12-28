import React, { useState } from "react";
import { useTranslation } from "react-i18next";
import { useDispatch } from "react-redux";
import { useLocation, useNavigate } from "react-router-dom";
import { Container } from "reactstrap";
import { Formik, Form } from "formik";
import * as Yup from "yup";
import { toast } from "react-toastify";
import { explain, register, signIn } from "../../api/client";
import Helmet from "../../components/Helmet/Helmet";
import CommonSection from "../../components/CommonSection/CommonSection";
import FormInput from "../../components/FormInput/FormInput";
import { signedIn } from "../../store/authSlice";
import "./account.css";

const eighteenYearsAgo = () => `${new Date().getFullYear() - 18}${new Date().toISOString().slice(4, 10)}`;

/** Sign in, or register. Both end with a token. */
function Account() {
  const { t } = useTranslation("global");
  const [isNew, setIsNew] = useState(false);
  const back = useLocation().state?.back ?? "/home";
  const dispatch = useDispatch();
  const navigate = useNavigate();

  const required = Yup.string().required(t("app.required"));
  const login = { email: required.email(t("app.badEmail")), password: isNew ? required.min(8, t("app.shortPassword")) : required };
  const customer = {
    firstName: required, lastName: required,
    birthDate: required.test("adult", t("app.adult"), (day) => !day || day <= eighteenYearsAgo()),
  };

  const onSubmit = async (values) => {
    try {
      dispatch(signedIn(await (isNew ? register(values) : signIn({ email: values.email, password: values.password }))));
      navigate(back);
    } catch (error) {
      toast.error(explain(error, t, "app.emailTaken"));
    }
  };

  return (
    <Helmet title={t("app.signIn")}>
      <CommonSection title={t(isNew ? "app.register" : "app.signIn")} />
      <Container>
        <Formik
          initialValues={{ firstName: "", lastName: "", birthDate: "", email: "", password: "" }}
          validationSchema={Yup.object().shape(isNew ? { ...customer, ...login } : login)}
          onSubmit={onSubmit}
        >
          {({ isSubmitting }) => (
            <Form className="account" noValidate>
              {isNew && (
                <>
                  <FormInput name="firstName" label={t("app.firstName")} autoComplete="given-name" />
                  <FormInput name="lastName" label={t("app.lastName")} autoComplete="family-name" />
                  <FormInput name="birthDate" type="date" label={t("app.birthDate")} autoComplete="bday" />
                </>
              )}
              <FormInput name="email" type="email" label={t("app.email")} autoComplete="email" />
              <FormInput name="password" type="password" label={t("app.password")} autoComplete={isNew ? "new-password" : "current-password"} />
              <button type="submit" disabled={isSubmitting}>{t(isNew ? "app.register" : "app.signIn")}</button>
              <button type="button" className="account__switch" onClick={() => setIsNew(!isNew)}>{t(isNew ? "app.haveAccount" : "app.noAccount")}</button>
            </Form>
          )}
        </Formik>
      </Container>
    </Helmet>
  );
}

export default Account;
