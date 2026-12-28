import React, { useEffect } from "react";

const Helmet = ({ title, children }) => {
  useEffect(() => {
    document.title = title ? `${title} | 2GO` : "2GO";
  }, [title]);
  return <div className="w-100">{children}</div>;
};

export default Helmet;
