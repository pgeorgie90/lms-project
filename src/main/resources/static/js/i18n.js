(function () {
  const translations = {
    el: {
      nav_dashboard: "Αρχική",
      nav_profile: "Προφίλ",
      nav_courses: "Μαθήματα",
      nav_my_courses: "Τα Μαθήματά μου",
      nav_gradebook: "Βαθμολόγιο",
      nav_deadlines: "Προθεσμίες",
      nav_admin: "Διαχείριση",
      lang_label: "Γλώσσα",

      dashboard_title: "Πίνακας Ελέγχου LMS",
      profile_title: "Προφίλ και Ρυθμίσεις Λογαριασμού",
      courses_title: "Μαθήματα",
      my_courses_title: "Τα Μαθήματά μου",
      admin_title: "Πίνακας Διαχείρισης",
      gradebook_title: "Βαθμολόγιο",
      deadlines_title: "Προθεσμίες",
      course_details_title: "Λεπτομέρειες Μαθήματος",

      section_user_info: "Στοιχεία Χρήστη",
      section_welcome: "Καλωσόρισες",
      section_overview: "Σύνοψη",
      section_quick_nav: "Γρήγορη Πλοήγηση",
      section_profile_info: "Το Προφίλ μου",
      section_update_name: "Αλλαγή Ονοματεπωνύμου",
      section_change_password: "Αλλαγή Κωδικού",
      section_search_courses: "Αναζήτηση / Φίλτρα / Ταξινόμηση Μαθημάτων",
      section_create_course: "Δημιουργία Μαθήματος",
      section_all_courses: "Όλα τα Μαθήματα",
      section_my_course_list: "Η Λίστα Μαθημάτων μου",
      section_admin_info: "Στοιχεία Διαχειριστή",
      section_user_management: "Διαχείριση Χρηστών",
      section_system_courses: "Όλα τα Μαθήματα",
      section_my_grades: "Οι Βαθμοί μου",
      section_instructor_gradebook: "Βαθμολόγιο Καθηγητή",
      section_upcoming_deadlines: "Επερχόμενες Προθεσμίες Αναθέσεων",
      section_announcements: "Ανακοινώσεις",
      section_add_announcement: "Προσθήκη Ανακοίνωσης",
      section_lessons: "Μαθήματα",
      section_add_lesson: "Προσθήκη Μαθήματος",
      section_assignments: "Εργασίες",
      section_add_assignment: "Προσθήκη Εργασίας",
      section_quizzes: "Quiz",
      section_add_quiz: "Προσθήκη Quiz",

      label_full_name: "Ονοματεπώνυμο",
      label_current_password: "Τρέχων κωδικός",
      label_new_password: "Νέος κωδικός",
      label_search_title: "Αναζήτηση με τίτλο",
      label_search_creator: "Φίλτρο με email δημιουργού",
      label_sort: "Ταξινόμηση",
      label_course_title: "Τίτλος",
      label_course_description: "Περιγραφή",
      label_select_course: "Επίλεξε μάθημα",
      label_announcement_title: "Τίτλος ανακοίνωσης",
      label_announcement_content: "Περιεχόμενο ανακοίνωσης",
      label_lesson_title: "Τίτλος μαθήματος",
      label_lesson_content: "Περιεχόμενο μαθήματος",
      label_lesson_file: "Αρχείο μαθήματος",
      label_assignment_title: "Τίτλος εργασίας",
      label_assignment_description: "Περιγραφή",
      label_assignment_due_date: "Ημερομηνία λήξης",
      label_quiz_title: "Τίτλος quiz",

      button_search: "Αναζήτηση",
      button_clear_filters: "Καθαρισμός Φίλτρων",
      button_create_course: "Δημιουργία Μαθήματος",
      button_load_gradebook: "Φόρτωση Βαθμολογίου",
      button_delete_user: "Διαγραφή Χρήστη",
      button_save_role: "Αποθήκευση Ρόλου",
      button_unenroll: "Απεγγραφή",
      button_save_profile: "Αποθήκευση Προφίλ",
      button_change_password: "Αλλαγή Κωδικού",
      button_create_announcement: "Δημιουργία Ανακοίνωσης",
      button_create_lesson: "Δημιουργία Μαθήματος",
      button_create_assignment: "Δημιουργία Εργασίας",
      button_create_quiz: "Δημιουργία Quiz",
      button_edit_announcement: "Επεξεργασία Ανακοίνωσης",
      button_delete_announcement: "Διαγραφή Ανακοίνωσης",
      button_edit_lesson: "Επεξεργασία Μαθήματος",
      button_delete_lesson: "Διαγραφή Μαθήματος",
      button_edit_assignment: "Επεξεργασία Εργασίας",
      button_delete_assignment: "Διαγραφή Εργασίας",
      button_view_submissions: "Προβολή Υποβολών",
      button_submit_assignment: "Υποβολή Εργασίας",
      button_delete_course: "Διαγραφή Μαθήματος",
      button_download_lesson_file: "Λήψη αρχείου μαθήματος",
      button_logout: "Αποσύνδεση",
      button_retry: "Δοκίμασε ξανά",

      sort_newest: "Νεότερα πρώτα",
      sort_oldest: "Παλαιότερα πρώτα",
      sort_title_asc: "Τίτλος Α-Ω",
      sort_title_desc: "Τίτλος Ω-Α",

      quick_profile: "Μετάβαση στο Προφίλ",
      quick_courses: "Μετάβαση στα Μαθήματα",
      quick_my_courses: "Μετάβαση στα Μαθήματά μου",
      quick_gradebook: "Μετάβαση στο Βαθμολόγιο",
      quick_deadlines: "Μετάβαση στις Προθεσμίες",
      quick_admin: "Μετάβαση στη Διαχείριση",

      modal_edit_lesson_title: "Επεξεργασία Μαθήματος",
      modal_current_file: "Τρέχον αρχείο",
      modal_replace_file: "Αντικατάσταση αρχείου",
      modal_remove_existing_file: "Διαγραφή υπάρχοντος αρχείου",
      button_save: "Αποθήκευση",
      button_close: "Κλείσιμο",
      text_no_file: "Χωρίς αρχείο",

      user_name: "Όνομα",
      user_email: "Email",
      user_role: "Ρόλος",
      system_error: "Σφάλμα συστήματος",
      loading_text: "Φόρτωση..."
    },
    en: {
      nav_dashboard: "Dashboard",
      nav_profile: "Profile",
      nav_courses: "Courses",
      nav_my_courses: "My Courses",
      nav_gradebook: "Gradebook",
      nav_deadlines: "Deadlines",
      nav_admin: "Admin Panel",
      lang_label: "Language",

      dashboard_title: "LMS Dashboard",
      profile_title: "Profile and Account Settings",
      courses_title: "Courses",
      my_courses_title: "My Courses",
      admin_title: "Admin Panel",
      gradebook_title: "Gradebook",
      deadlines_title: "Deadlines",
      course_details_title: "Course Details",

      section_user_info: "User Info",
      section_welcome: "Welcome",
      section_overview: "Overview",
      section_quick_nav: "Quick Navigation",
      section_profile_info: "My Profile",
      section_update_name: "Update Full Name",
      section_change_password: "Change Password",
      section_search_courses: "Search / Filter / Sort Courses",
      section_create_course: "Create Course",
      section_all_courses: "All Courses",
      section_my_course_list: "My Course List",
      section_admin_info: "Admin Info",
      section_user_management: "User Management",
      section_system_courses: "All Courses",
      section_my_grades: "My Grades",
      section_instructor_gradebook: "Instructor Gradebook",
      section_upcoming_deadlines: "Upcoming Assignment Deadlines",
      section_announcements: "Announcements",
      section_add_announcement: "Add Announcement",
      section_lessons: "Lessons",
      section_add_lesson: "Add Lesson",
      section_assignments: "Assignments",
      section_add_assignment: "Add Assignment",
      section_quizzes: "Quizzes",
      section_add_quiz: "Add Quiz",

      label_full_name: "Full name",
      label_current_password: "Current password",
      label_new_password: "New password",
      label_search_title: "Search by title",
      label_search_creator: "Filter by creator email",
      label_sort: "Sort",
      label_course_title: "Title",
      label_course_description: "Description",
      label_select_course: "Select course",
      label_announcement_title: "Announcement title",
      label_announcement_content: "Announcement content",
      label_lesson_title: "Lesson title",
      label_lesson_content: "Lesson content",
      label_lesson_file: "Lesson file",
      label_assignment_title: "Assignment title",
      label_assignment_description: "Description",
      label_assignment_due_date: "Due date",
      label_quiz_title: "Quiz title",

      button_search: "Search",
      button_clear_filters: "Clear Filters",
      button_create_course: "Create Course",
      button_load_gradebook: "Load Gradebook",
      button_delete_user: "Delete User",
      button_save_role: "Save Role",
      button_unenroll: "Unenroll",
      button_save_profile: "Save Profile",
      button_change_password: "Change Password",
      button_create_announcement: "Create Announcement",
      button_create_lesson: "Create Lesson",
      button_create_assignment: "Create Assignment",
      button_create_quiz: "Create Quiz",
      button_edit_announcement: "Edit Announcement",
      button_delete_announcement: "Delete Announcement",
      button_edit_lesson: "Edit Lesson",
      button_delete_lesson: "Delete Lesson",
      button_edit_assignment: "Edit Assignment",
      button_delete_assignment: "Delete Assignment",
      button_view_submissions: "View Submissions",
      button_submit_assignment: "Submit Assignment",
      button_delete_course: "Delete Course",
      button_download_lesson_file: "Download lesson file",
      button_logout: "Logout",
      button_retry: "Retry",

      sort_newest: "Newest first",
      sort_oldest: "Oldest first",
      sort_title_asc: "Title A-Z",
      sort_title_desc: "Title Z-A",

      quick_profile: "Go to Profile",
      quick_courses: "Go to Courses",
      quick_my_courses: "Go to My Courses",
      quick_gradebook: "Go to Gradebook",
      quick_deadlines: "Go to Deadlines",
      quick_admin: "Go to Admin Panel",

      modal_edit_lesson_title: "Edit Lesson",
      modal_current_file: "Current file",
      modal_replace_file: "Replace file",
      modal_remove_existing_file: "Remove existing file",
      button_save: "Save",
      button_close: "Close",
      text_no_file: "No file",

      user_name: "Name",
      user_email: "Email",
      user_role: "Role",
      system_error: "System error",
      loading_text: "Loading..."
    }
  };

  function getLang() {
    return localStorage.getItem("appLang") || "en";
  }

  function setLang(lang) {
    localStorage.setItem("appLang", lang);
  }

  function t(key) {
    const lang = getLang();
    return translations[lang]?.[key] || key;
  }

  function applyTranslations() {
    document.querySelectorAll("[data-i18n]").forEach(el => {
      const key = el.getAttribute("data-i18n");
      el.textContent = t(key);
    });

    document.querySelectorAll("[data-i18n-placeholder]").forEach(el => {
      const key = el.getAttribute("data-i18n-placeholder");
      el.setAttribute("placeholder", t(key));
    });

    const switcher = document.getElementById("languageSwitcher");
    if (switcher) {
      switcher.value = getLang();
    }
  }

  document.addEventListener("DOMContentLoaded", () => {
    const switcher = document.getElementById("languageSwitcher");
    if (switcher) {
      switcher.value = getLang();
      switcher.addEventListener("change", () => {
        setLang(switcher.value);
        applyTranslations();
        window.dispatchEvent(new CustomEvent("app-language-changed"));
      });
    }

    applyTranslations();
  });

  window.appI18n = {
    t,
    getLang,
    setLang,
    applyTranslations
  };
})();
