export const navigationItems = [
  {
    path: "/dashboard",
    label: "Dashboard",
    shortLabel: "Home",
    subtitle: "Choir health, service flow, and this week's liturgy.",
    icon: "praying-hands",
  },
  {
    path: "/members",
    label: "Member Registry",
    shortLabel: "Members",
    subtitle: "Directory, choirs, attendance, and pastoral follow-up.",
    icon: "choir-group",
  },
  {
    path: "/events",
    label: "Events Board",
    shortLabel: "Events",
    subtitle: "Calendar planning for services, rehearsals, and meetings.",
    icon: "calendar",
  },
  {
    path: "/schedule",
    label: "Song Schedule",
    shortLabel: "Songs",
    subtitle: "Arrange hymns and liturgy order with a tactile timeline.",
    icon: "music-note",
  },
  {
    path: "/reminders",
    label: "Practice Reminders",
    shortLabel: "Alerts",
    subtitle: "Bell reminders, choir nudges, and Sunday readiness.",
    icon: "bell",
  },
  {
    path: "/album",
    label: "Photo Album",
    shortLabel: "Album",
    subtitle: "Masonry memories from worship, festivals, and rehearsals.",
    icon: "photo-album",
  },
  {
    path: "/library",
    label: "Music Library",
    shortLabel: "Library",
    subtitle: "Hymnals, lyrics, sources, keys, and rehearsal playback.",
    icon: "speaker-large",
  },
  {
    path: "/finance",
    label: "Finance",
    shortLabel: "Finance",
    subtitle: "Collections, contributors, monthly goals, and expenses.",
    icon: "offering-box",
  },
  {
    path: "/reports",
    label: "Reports",
    shortLabel: "Reports",
    subtitle: "Attendance trends, choir participation, and export-ready views.",
    icon: "presentation-screen",
  },
];

export const dashboardQuickActions = [
  "Add pastoral note",
  "Schedule choir rehearsal",
  "Export attendance sheet",
  "Record special offering",
];

export const memberRoleOptions = [
  "ROLE_MEMBER",
  "ROLE_VOLUNTEER",
  "ROLE_COMMITTEE_MEMBER",
  "ROLE_SECRETARY",
  "ROLE_TREASURER",
  "ROLE_PASTOR",
  "ROLE_CHURCH_ADMIN",
];

export const choirOptions = [
  "Parish Choir",
  "Youth Choir",
  "Festival Choir",
  "Tamil Choir",
];

export const memberStatusOptions = ["ACTIVE", "PENDING", "INACTIVE"];

export const eventTypeOptions = ["Service", "Practice", "Rehearsal", "Meeting"];

export const reminderChannelOptions = ["SMS", "WHATSAPP", "EMAIL"];

export const reminderInitialState = {
  title: "",
  groupName: "Parish Choir",
  scheduleLabel: "",
  message: "",
  channel: "SMS",
  enabled: true,
};

export const memberInitialState = {
  id: null,
  name: "",
  email: "",
  phone: "",
  age: "",
  gender: "",
  occupation: "",
  choirName: "Parish Choir",
  memberStatus: "ACTIVE",
  memberRole: "ROLE_MEMBER",
  address: "",
  churchId: "",
  branchId: "",
};

export const eventInitialState = {
  id: null,
  title: "",
  type: "Service",
  location: "",
  description: "",
  startTime: "",
  endTime: "",
  churchId: "",
  branchId: "",
};

export const donationInitialState = {
  kind: "donation",
  memberId: "",
  amount: "",
  type: "Tithe",
  paymentMode: "Cash",
  date: "",
};

export const expenseInitialState = {
  kind: "expense",
  category: "",
  amount: "",
  description: "",
  billPath: "",
  date: "",
};

export const photoInitialState = {
  title: "",
  caption: "",
  tone: "sage",
  imageUrl: "",
};

export const librarySongInitialState = {
  number: "",
  title: "",
  source: "NEH",
  musicalKey: "",
  tempo: "",
  meter: "",
  tags: "",
  lyrics: "",
  audioUrl: "",
};

export const scheduleInitialState = {
  id: null,
  title: "",
  note: "",
  serviceTime: "",
  songs: [],
  firstSongId: "",
};
