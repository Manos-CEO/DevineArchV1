import { useId } from "react";

function createIds(seed) {
  return {
    shadow: `${seed}-shadow`,
    wood: `${seed}-wood`,
    paper: `${seed}-paper`,
    blue: `${seed}-blue`,
    copper: `${seed}-copper`,
    gold: `${seed}-gold`,
    silver: `${seed}-silver`,
    skin: `${seed}-skin`,
    green: `${seed}-green`,
    plum: `${seed}-plum`,
    dark: `${seed}-dark`,
  };
}

function IconDefs({ ids }) {
  return (
    <defs>
      <filter id={ids.shadow} x="-30%" y="-30%" width="160%" height="170%">
        <feDropShadow dx="0" dy="8" stdDeviation="6" floodColor="#23282c" floodOpacity="0.22" />
      </filter>
      <linearGradient id={ids.wood} x1="0%" y1="0%" x2="100%" y2="100%">
        <stop offset="0%" stopColor="#E0B188" />
        <stop offset="100%" stopColor="#9D633D" />
      </linearGradient>
      <linearGradient id={ids.paper} x1="0%" y1="0%" x2="100%" y2="100%">
        <stop offset="0%" stopColor="#FFFDF8" />
        <stop offset="100%" stopColor="#E7DFD1" />
      </linearGradient>
      <linearGradient id={ids.blue} x1="0%" y1="0%" x2="100%" y2="100%">
        <stop offset="0%" stopColor="#81B4E8" />
        <stop offset="100%" stopColor="#4A8BC2" />
      </linearGradient>
      <linearGradient id={ids.copper} x1="0%" y1="0%" x2="100%" y2="100%">
        <stop offset="0%" stopColor="#D9A17B" />
        <stop offset="100%" stopColor="#A35F38" />
      </linearGradient>
      <linearGradient id={ids.gold} x1="0%" y1="0%" x2="100%" y2="100%">
        <stop offset="0%" stopColor="#F9D56E" />
        <stop offset="100%" stopColor="#C58C2D" />
      </linearGradient>
      <linearGradient id={ids.silver} x1="0%" y1="0%" x2="100%" y2="100%">
        <stop offset="0%" stopColor="#ECEFF1" />
        <stop offset="100%" stopColor="#90A4AE" />
      </linearGradient>
      <linearGradient id={ids.skin} x1="0%" y1="0%" x2="100%" y2="100%">
        <stop offset="0%" stopColor="#F2C49B" />
        <stop offset="100%" stopColor="#D38D67" />
      </linearGradient>
      <linearGradient id={ids.green} x1="0%" y1="0%" x2="100%" y2="100%">
        <stop offset="0%" stopColor="#7CA39A" />
        <stop offset="100%" stopColor="#476E66" />
      </linearGradient>
      <linearGradient id={ids.plum} x1="0%" y1="0%" x2="100%" y2="100%">
        <stop offset="0%" stopColor="#B29AC8" />
        <stop offset="100%" stopColor="#74628C" />
      </linearGradient>
      <linearGradient id={ids.dark} x1="0%" y1="0%" x2="100%" y2="100%">
        <stop offset="0%" stopColor="#3E3E45" />
        <stop offset="100%" stopColor="#151619" />
      </linearGradient>
    </defs>
  );
}

function baseShadow() {
  return <ellipse cx="64" cy="110" rx="34" ry="10" fill="rgba(24, 28, 31, 0.15)" />;
}

function renderIcon(name, ids) {
  switch (name) {
    case "service-schedule":
      return (
        <>
          {baseShadow()}
          <rect x="28" y="22" width="72" height="68" rx="12" fill={`url(#${ids.wood})`} />
          <rect x="39" y="31" width="50" height="48" rx="8" fill={`url(#${ids.paper})`} />
          <rect x="45" y="38" width="38" height="6" rx="3" fill="#A35F38" opacity="0.85" />
          <rect x="47" y="49" width="22" height="4" rx="2" fill="#9EB7AE" />
          <rect x="47" y="57" width="28" height="4" rx="2" fill="#C4B8A4" />
          <circle cx="54" cy="68" r="4" fill="#4CAF50" />
          <path d="M52 68l2 2 4-5" stroke="#FFF" strokeWidth="1.8" fill="none" strokeLinecap="round" />
          <path d="M72 66c3-4 8-1 6 3-2 4-6 6-6 6s-5-2-6-6c-1-4 3-7 6-3z" fill="#D67A76" />
        </>
      );
    case "music-note":
      return (
        <>
          {baseShadow()}
          <rect x="33" y="24" width="62" height="74" rx="12" fill={`url(#${ids.paper})`} />
          <path d="M50 35v27c0 5 8 6 11 1V45l16-4v18c0 5 8 7 11 2V31l-38 10z" fill={`url(#${ids.blue})`} />
          <circle cx="46" cy="78" r="6" fill={`url(#${ids.blue})`} />
          <circle cx="73" cy="75" r="6" fill={`url(#${ids.blue})`} />
        </>
      );
    case "microphone":
      return (
        <>
          {baseShadow()}
          <rect x="50" y="20" width="28" height="30" rx="14" fill={`url(#${ids.copper})`} />
          <rect x="57" y="50" width="14" height="18" rx="7" fill={`url(#${ids.dark})`} />
          <path d="M64 68v18" stroke="#302722" strokeWidth="5" strokeLinecap="round" />
          <path d="M64 84c0 11-8 18-18 18" stroke="#41342C" strokeWidth="4" fill="none" strokeLinecap="round" />
          <path d="M46 102h38" stroke="#41342C" strokeWidth="4" strokeLinecap="round" />
          <path d="M54 28h20M54 34h20M54 40h20" stroke="#F3D1B6" strokeWidth="2" strokeLinecap="round" opacity="0.6" />
        </>
      );
    case "speaker-large":
      return (
        <>
          {baseShadow()}
          <rect x="35" y="18" width="58" height="82" rx="14" fill={`url(#${ids.copper})`} />
          <circle cx="64" cy="67" r="18" fill={`url(#${ids.dark})`} />
          <circle cx="64" cy="67" r="9" fill={`url(#${ids.silver})`} />
          <circle cx="64" cy="37" r="9" fill={`url(#${ids.dark})`} />
          <circle cx="64" cy="37" r="4" fill={`url(#${ids.silver})`} />
          <circle cx="45" cy="29" r="2" fill="#F4E7DD" />
          <circle cx="83" cy="29" r="2" fill="#F4E7DD" />
          <circle cx="45" cy="89" r="2" fill="#F4E7DD" />
          <circle cx="83" cy="89" r="2" fill="#F4E7DD" />
        </>
      );
    case "speaker-small":
      return (
        <>
          {baseShadow()}
          <rect x="38" y="28" width="52" height="62" rx="14" fill={`url(#${ids.copper})`} />
          <circle cx="64" cy="58" r="16" fill={`url(#${ids.dark})`} />
          <circle cx="64" cy="58" r="8" fill={`url(#${ids.silver})`} />
          <circle cx="64" cy="40" r="5" fill={`url(#${ids.dark})`} />
        </>
      );
    case "guitar":
      return (
        <>
          {baseShadow()}
          <rect x="69" y="20" width="10" height="47" rx="4" fill={`url(#${ids.wood})`} />
          <path d="M63 24h23" stroke="#F4E7DD" strokeWidth="3" strokeLinecap="round" />
          <path d="M58 36c-8 0-15 7-15 16 0 10 8 19 18 19 7 0 12-4 14-8 2 4 7 8 14 8 10 0 18-9 18-19 0-9-7-16-15-16-4 0-8 2-11 4-3-2-7-4-12-4-5 0-9 2-11 4z" fill={`url(#${ids.wood})`} />
          <circle cx="64" cy="52" r="6" fill="#704222" />
          <path d="M64 20v44M69 20v43M74 20v42M79 20v41" stroke="#F5F0E9" strokeWidth="1" />
        </>
      );
    case "drum-kit":
      return (
        <>
          {baseShadow()}
          <circle cx="44" cy="44" r="12" fill={`url(#${ids.gold})`} />
          <circle cx="84" cy="44" r="12" fill={`url(#${ids.gold})`} />
          <circle cx="64" cy="70" r="19" fill={`url(#${ids.blue})`} />
          <circle cx="46" cy="72" r="13" fill={`url(#${ids.blue})`} />
          <circle cx="82" cy="72" r="13" fill={`url(#${ids.blue})`} />
          <path d="M44 56v18M84 56v18M64 89v12M46 84v12M82 84v12" stroke="#8E99A3" strokeWidth="3" strokeLinecap="round" />
        </>
      );
    case "choir-leader":
      return (
        <>
          {baseShadow()}
          <circle cx="64" cy="33" r="14" fill={`url(#${ids.skin})`} />
          <path d="M52 48c4-5 7-6 12-6s8 1 12 6v35H52z" fill={`url(#${ids.blue})`} />
          <path d="M52 52L38 64" stroke={`url(#${ids.skin})`} strokeWidth="8" strokeLinecap="round" />
          <path d="M76 53l18-17" stroke={`url(#${ids.skin})`} strokeWidth="8" strokeLinecap="round" />
          <path d="M58 26c3-5 12-6 18 0" stroke="#5B4032" strokeWidth="5" strokeLinecap="round" />
        </>
      );
    case "keyboard":
      return (
        <>
          {baseShadow()}
          <rect x="26" y="40" width="76" height="40" rx="10" fill={`url(#${ids.dark})`} />
          <rect x="34" y="48" width="60" height="18" rx="4" fill="#F7F6F2" />
          <path d="M40 48v18M48 48v18M56 48v18M64 48v18M72 48v18M80 48v18M88 48v18" stroke="#B8B1A8" strokeWidth="1" />
          <rect x="40" y="48" width="5" height="10" rx="1.5" fill="#1E1E20" />
          <rect x="52" y="48" width="5" height="10" rx="1.5" fill="#1E1E20" />
          <rect x="68" y="48" width="5" height="10" rx="1.5" fill="#1E1E20" />
          <rect x="80" y="48" width="5" height="10" rx="1.5" fill="#1E1E20" />
          <circle cx="40" cy="72" r="4" fill={`url(#${ids.gold})`} />
          <circle cx="54" cy="72" r="4" fill={`url(#${ids.copper})`} />
          <circle cx="68" cy="72" r="4" fill={`url(#${ids.blue})`} />
        </>
      );
    case "choir-group":
      return (
        <>
          {baseShadow()}
          <circle cx="44" cy="34" r="10" fill={`url(#${ids.skin})`} />
          <circle cx="64" cy="28" r="12" fill={`url(#${ids.skin})`} />
          <circle cx="86" cy="35" r="10" fill={`url(#${ids.skin})`} />
          <path d="M34 45h20v28H34z" fill={`url(#${ids.plum})`} />
          <path d="M50 40h28v33H50z" fill={`url(#${ids.blue})`} />
          <path d="M76 46h20v27H76z" fill={`url(#${ids.green})`} />
          <rect x="38" y="50" width="12" height="15" rx="2" fill={`url(#${ids.paper})`} />
          <rect x="58" y="48" width="12" height="17" rx="2" fill={`url(#${ids.paper})`} />
          <rect x="80" y="51" width="12" height="15" rx="2" fill={`url(#${ids.paper})`} />
        </>
      );
    case "presentation-screen":
      return (
        <>
          {baseShadow()}
          <rect x="28" y="22" width="72" height="46" rx="8" fill={`url(#${ids.paper})`} />
          <path d="M33 60l18-16 12 10 16-18 16 24z" fill={`url(#${ids.green})`} />
          <circle cx="82" cy="36" r="7" fill={`url(#${ids.gold})`} />
          <path d="M64 68v18M54 88h20" stroke="#5F6166" strokeWidth="4" strokeLinecap="round" />
        </>
      );
    case "lyric-leader":
      return (
        <>
          {baseShadow()}
          <path d="M28 35c0-10 8-18 18-18h35c11 0 19 8 19 18v23c0 10-8 18-19 18H61l-14 14v-14H46c-10 0-18-8-18-18z" fill={`url(#${ids.paper})`} />
          <text x="64" y="48" textAnchor="middle" fontSize="10" fontWeight="700" fill="#476E66" fontFamily="DM Sans, sans-serif">Lyric</text>
          <text x="64" y="61" textAnchor="middle" fontSize="10" fontWeight="700" fill="#476E66" fontFamily="DM Sans, sans-serif">Leader</text>
        </>
      );
    case "offering-box":
      return (
        <>
          {baseShadow()}
          <rect x="34" y="38" width="60" height="42" rx="8" fill={`url(#${ids.copper})`} />
          <rect x="40" y="32" width="48" height="10" rx="4" fill="#B96F45" />
          <path d="M64 46v18M55 55h18" stroke="#F6E7D4" strokeWidth="4" strokeLinecap="round" />
          <circle cx="92" cy="35" r="8" fill={`url(#${ids.gold})`} />
          <path d="M25 60c5-7 14-7 18 0" stroke={`url(#${ids.skin})`} strokeWidth="8" strokeLinecap="round" />
        </>
      );
    case "praying-hands":
      return (
        <>
          {baseShadow()}
          <path d="M50 85c-7-10-11-23-7-40 2-8 10-8 13-2l6 13 2-29c1-8 11-9 12 0l2 28 7-15c3-6 11-5 13 2 4 16 0 30-7 43z" fill={`url(#${ids.skin})`} />
          <path d="M39 78h20v14H34z" fill={`url(#${ids.blue})`} />
          <path d="M69 78h21v14H69z" fill={`url(#${ids.blue})`} />
        </>
      );
    case "bell":
      return (
        <>
          {baseShadow()}
          <path d="M40 34h48" stroke={`url(#${ids.dark})`} strokeWidth="7" strokeLinecap="round" />
          <path d="M48 34c5-14 27-14 32 0" stroke={`url(#${ids.dark})`} strokeWidth="6" fill="none" strokeLinecap="round" />
          <path d="M44 48c0-16 10-26 20-26s20 10 20 26v16H44z" fill={`url(#${ids.gold})`} />
          <path d="M40 64h48" stroke="#BE8833" strokeWidth="6" strokeLinecap="round" />
          <circle cx="64" cy="84" r="5" fill="#8A5E24" />
        </>
      );
    case "photo-album":
      return (
        <>
          {baseShadow()}
          <rect x="30" y="36" width="34" height="42" rx="6" fill={`url(#${ids.paper})`} transform="rotate(-8 30 36)" />
          <rect x="58" y="26" width="36" height="46" rx="6" fill={`url(#${ids.paper})`} />
          <rect x="40" y="42" width="16" height="16" rx="4" fill={`url(#${ids.gold})`} />
          <path d="M61 55l8-10 7 6 8-12 8 16z" fill={`url(#${ids.green})`} />
          <circle cx="74" cy="39" r="4" fill={`url(#${ids.gold})`} />
        </>
      );
    case "calendar":
      return (
        <>
          {baseShadow()}
          <rect x="31" y="24" width="66" height="60" rx="12" fill={`url(#${ids.paper})`} />
          <rect x="31" y="24" width="66" height="16" rx="12" fill={`url(#${ids.copper})`} />
          <path d="M47 18v12M81 18v12" stroke="#7F4D33" strokeWidth="5" strokeLinecap="round" />
          <rect x="42" y="48" width="16" height="14" rx="4" fill={`url(#${ids.green})`} />
          <text x="50" y="58" textAnchor="middle" fontSize="10" fontWeight="700" fill="#FFF" fontFamily="DM Sans, sans-serif">12</text>
          <rect x="64" y="48" width="20" height="5" rx="2" fill="#CDBEA8" />
          <rect x="64" y="58" width="16" height="5" rx="2" fill="#D6CBBB" />
        </>
      );
    case "cross":
      return (
        <>
          {baseShadow()}
          <rect x="57" y="20" width="14" height="70" rx="5" fill={`url(#${ids.wood})`} />
          <rect x="39" y="36" width="50" height="14" rx="5" fill={`url(#${ids.wood})`} />
        </>
      );
    default:
      return (
        <>
          {baseShadow()}
          <circle cx="64" cy="54" r="24" fill={`url(#${ids.green})`} />
          <circle cx="64" cy="54" r="10" fill={`url(#${ids.paper})`} opacity="0.7" />
        </>
      );
  }
}

export default function IconArtwork({ name, size = 64, className = "", title = "" }) {
  const seed = useId().replace(/:/g, "");
  const ids = createIds(seed);

  return (
    <svg
      viewBox="0 0 128 128"
      width={size}
      height={size}
      className={className}
      role="img"
      aria-label={title || name}
    >
      <IconDefs ids={ids} />
      <g filter={`url(#${ids.shadow})`}>{renderIcon(name, ids)}</g>
    </svg>
  );
}
