# Hotel Management System (HMS)

![Java](https://img.shields.io/badge/Java-17%2B-ED8B00?style=for-the-badge&logo=openjdk )
![JavaFX](https://img.shields.io/badge/JavaFX-17.0.6-007396?style=for-the-badge&logo=openjfx )
![Maven](https://img.shields.io/badge/Maven-3.8.1-C71A36?style=for-the-badge&logo=apache-maven )
![Status](https://img.shields.io/badge/Status-Completed-2ea44f?style=for-the-badge )

A complete, desktop-based Hotel Management System built with Java and JavaFX. This application provides a modern, role-based interface for managing hotel operations, including reservations, room management, guest services, and staff duties.

The user interface is designed to be eye-catching and professional, featuring a "Glass & Aurora" theme with fluid animations, translucent effects, and a dynamic color palette for an exceptional user experience.

---

## 🌟 Key Features

The system is built around four distinct user roles, each with a dedicated dashboard and specific functionalities.

#### 1. **Admin (Manager) Dashboard**
*   **Live Overview:** View real-time statistics on room occupancy and availability.
*   **Room Management:** Add new rooms to the system and remove existing ones.
*   **Financial Reporting:** Filter all reservations by date to generate dynamic revenue reports.
*   **User Oversight:** View a complete list of all registered users in the system (Guests, Receptionists, Housekeepers).

#### 2. **Guest Dashboard**
*   **Self-Service Portal:** Guests can register for a new account and log in.
*   **Room Search & Booking:** Search for available rooms based on dates and type, and book directly.
*   **Booking History:** View a clean, tabulated history of all past and upcoming reservations.

#### 3. **Receptionist Dashboard**
*   **Front-Desk Operations:** Manage the daily flow of guests with a live reservation list.
*   **Check-In/Check-Out:** Seamlessly check guests in and out with a single click, automatically updating the room's status.
*   **Guest Management:** View a list of all registered guests.

#### 4. **Housekeeper Dashboard**
*   **Task-Oriented UI:** View a list of all rooms that require cleaning after a guest checks out.
*   **Status Updates:** Mark rooms as "In Service" when cleaning begins and "Clean" when finished, making them available for the next guest.

---

## 🚀 Technology Stack

*   **Backend Logic:** Java (JDK 17+)
*   **Graphical User Interface (GUI):** JavaFX 17.0.6
*   **Build Automation:** Apache Maven
*   **Data Persistence:** Native Java Object Serialization (`.dat` files) for a simple and robust local database.


## 🛠️ Getting Started

Follow these instructions to get a copy of the project up and running on your local machine for development and testing purposes.

### Prerequisites

*   **Java Development Kit (JDK):** Version 17 or later.
*   **Apache Maven:** Version 3.6 or later.
*   **An IDE:** IntelliJ IDEA or Eclipse are recommended.

### Installation & Setup

1.  **Clone the repository:**
    ```sh
    git clone https://github.com/ammarsaleh111/Hotel_Management_System.git
    ```

2.  **Navigate to the project directory:**
    ```sh
    cd Hotel_Management_System
    ```

3.  **Open the project in your IDE:**
    *   In IntelliJ IDEA, select `File -> Open...` and choose the cloned project's `pom.xml` file.
    *   The IDE will automatically detect it as a Maven project and download the required dependencies.

4.  **Run the application:**
    *   Locate the `Main.java` file in `src/main/java/com/example/hmss/`.
    *   Right-click the file and select `Run 'Main.main( )'`.

The application should now launch, starting with the animated login screen.

---

## 👥 Credits & Acknowledgements

This project was brought to life by the collaborative effort of a dedicated team.

*   **[Ammar Ahmed Saleh]** - *Backend Logic & Database*
*   **[Seif Emad Eldin]** - *UI/UX Design & Styling*
*   **[Islam Bassem]** - *Testing & Quality Assurance*

Special thanks to everyone who contributed with ideas, feedback, and support throughout the development process.
