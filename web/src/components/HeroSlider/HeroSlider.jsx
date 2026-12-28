import React from "react";
import Slider from "react-slick";
import "./hero-slider.css";

const settings = {
  fade: true,
  speed: 2000,
  autoplaySpeed: 3000,
  infinite: true,
  autoplay: !window.matchMedia("(prefers-reduced-motion: reduce)").matches,
  arrows: false,
  pauseOnHover: false,
};

const HeroSlider = () => (
  <Slider {...settings} className="hero__slider">
    <div className="slider__item slider__item-01" />
    <div className="slider__item slider__item-02" />
    <div className="slider__item slider__item-03" />
  </Slider>
);

export default HeroSlider;
