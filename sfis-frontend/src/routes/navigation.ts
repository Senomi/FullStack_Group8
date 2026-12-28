export interface NavItem {
  label: string
  to: string
}

export interface NavGroup {
  title: string
  owner?: string
  items: NavItem[]
}

const item = (label: string, to: string): NavItem => ({ label, to })

export const navigation: NavGroup[] = [
  {
    title: 'Overview',
    items: [item('Dashboard', '/dashboard'), item('My profile', '/profile')],
  },
  {
    title: 'User & support',
    owner: 'Member 01',
    items: [
      item('Users', '/users'),
      item('Students', '/students'),
      item('Lecturers', '/lecturers'),
      item('Disciplinary', '/disciplinary'),
      item('Complaints', '/complaints'),
      item('Chatbot & FAQ', '/chatbot'),
      item('Notifications', '/notifications'),
    ],
  },
  {
    title: 'Academic',
    owner: 'Member 02',
    items: [
      item('Academic years', '/academic/years'),
      item('Semesters', '/academic/semesters'),
      item('Courses', '/academic/courses'),
      item('Subjects', '/academic/subjects'),
      item('Subject assignments', '/academic/subject-assignments'),
      item('Registrations', '/academic/registrations'),
      item('Examination eligibility', '/academic/eligibility'),
      item('Exam timetables', '/academic/exam-timetables'),
      item('Repeat applications', '/academic/repeat-applications'),
      item('Medical applications', '/academic/medical-applications'),
    ],
  },
  {
    title: 'Results',
    owner: 'Member 03',
    items: [
      item('Upload results', '/results/upload'),
      item('Submissions', '/results/submissions'),
      item('Approvals', '/results/approvals'),
      item('Publications', '/results/publications'),
      item('Student results', '/results/student'),
      item('Revisions', '/results/revisions'),
    ],
  },
  {
    title: 'Analytics',
    owner: 'Member 04',
    items: [
      item('Student analytics', '/analytics/students'),
      item('Admin analytics', '/analytics/admin'),
      item('Rankings', '/analytics/rankings'),
      item("Dean's List", '/analytics/deans-list'),
      item('Transcripts', '/analytics/transcripts'),
      item('Lookups', '/analytics/lookups'),
    ],
  },
]
