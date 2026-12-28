import React from "react";

/** A name on the left, its value on the right. */
const InfoRow = ({ name, children }) => (
  <div className="car-details-card-row">
    <span>{name}</span>
    <span className="car-details-card-value">{children}</span>
  </div>
);

export default InfoRow;
