import React from 'react';

/** Decorative illustration of connected cloud, software, data and security services. */
export const HeroArt = () => (
  <svg className="hero-art" viewBox="0 0 560 440" role="img" aria-label="Illustration of connected cloud, software and data services">
    <defs>
      <linearGradient id="ha-card" x1="0" y1="0" x2="0" y2="1">
        <stop offset="0" stopColor="#1F3D66" />
        <stop offset="1" stopColor="#18335A" />
      </linearGradient>
    </defs>
    <g fill="none" stroke="#2E5185" strokeWidth="1.5">
      <path d="M120 220 H200 M360 220 H440 M280 120 V160 M280 280 V320" />
      <circle cx="280" cy="220" r="150" strokeDasharray="4 8" />
      <circle cx="280" cy="220" r="205" stroke="#22436F" strokeDasharray="2 10" />
    </g>
    <g>
      <rect x="190" y="160" width="180" height="120" rx="16" fill="url(#ha-card)" stroke="#2563EB" strokeWidth="1.5" />
      <rect x="208" y="180" width="70" height="10" rx="5" fill="#14B8A6" />
      <rect x="208" y="200" width="144" height="8" rx="4" fill="#3B5F94" />
      <rect x="208" y="216" width="120" height="8" rx="4" fill="#3B5F94" />
      <g fill="#2563EB">
        <rect x="208" y="238" width="18" height="26" rx="3" />
        <rect x="232" y="230" width="18" height="34" rx="3" />
        <rect x="256" y="244" width="18" height="20" rx="3" />
      </g>
      <rect x="286" y="236" width="66" height="28" rx="6" fill="#14B8A6" opacity=".9" />
    </g>
    <g className="ha-node ha-n1">
      <circle cx="280" cy="80" r="40" fill="#18335A" stroke="#14B8A6" strokeWidth="1.5" />
      <path
        d="M262 88a10 10 0 01-1-19.9A13 13 0 01286 66a9 9 0 01-1 22z"
        fill="none"
        stroke="#E6EEF8"
        strokeWidth="2.2"
        strokeLinejoin="round"
      />
    </g>
    <g className="ha-node ha-n2">
      <circle cx="80" cy="220" r="40" fill="#18335A" stroke="#2563EB" strokeWidth="1.5" />
      <path
        d="M70 210l-10 10 10 10M90 210l10 10-10 10M84 204l-8 32"
        fill="none"
        stroke="#E6EEF8"
        strokeWidth="2.2"
        strokeLinecap="round"
        strokeLinejoin="round"
      />
    </g>
    <g className="ha-node ha-n3">
      <circle cx="480" cy="220" r="40" fill="#18335A" stroke="#2563EB" strokeWidth="1.5" />
      <path d="M466 204h28v12h-28zM466 224h28v12h-28z" fill="none" stroke="#E6EEF8" strokeWidth="2.2" strokeLinejoin="round" />
    </g>
    <g className="ha-node ha-n4">
      <circle cx="280" cy="360" r="40" fill="#18335A" stroke="#14B8A6" strokeWidth="1.5" />
      <path d="M280 344l14 5v9c0 8-6 14-14 16-8-2-14-8-14-16v-9z" fill="none" stroke="#E6EEF8" strokeWidth="2.2" strokeLinejoin="round" />
    </g>
    <g fill="#14B8A6">
      <circle cx="200" cy="220" r="4" />
      <circle cx="360" cy="220" r="4" />
      <circle cx="280" cy="160" r="4" />
      <circle cx="280" cy="280" r="4" />
    </g>
  </svg>
);
