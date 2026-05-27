import java.sql.*;
import java.util.Scanner;

public class PomonaTransit {
    static final String URL = System.getenv("DB_URL");
    static final String USER = System.getenv("DB_USER");
    static final String PASSWORD = System.getenv("DB_PASSWORD");

    public static void main(String[] args) throws SQLException {
        Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
        System.out.println("Connected to Oracle successfully!");
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\n=== Pomona Transit System ===");
            System.out.println("1. Display trip schedule");
            System.out.println("2. Edit trip offering");
            System.out.println("3. Display stops of a trip");
            System.out.println("4. Display weekly schedule of a driver");
            System.out.println("5. Add a driver");
            System.out.println("6. Add a bus");
            System.out.println("7. Delete a bus");
            System.out.println("8. Record actual trip data");
            System.out.println("0. Exit");
            System.out.print("Choose an option: ");

            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1: displaySchedule(conn, scanner); break;
                case 2: editTripOffering(conn, scanner); break;
                case 3: displayStops(conn, scanner); break;
                case 4: displayWeeklySchedule(conn, scanner); break;
                case 5: addDriver(conn, scanner); break;
                case 6: addBus(conn, scanner); break;
                case 7: deleteBus(conn, scanner); break;
                case 8: recordActualData(conn, scanner); break;
                case 0: System.out.println("Goodbye!"); conn.close(); return;
                default: System.out.println("Invalid option.");
            }
        }
    }

    static void displaySchedule(Connection conn, Scanner scanner) throws SQLException {
        System.out.print("Enter Start Location: ");
        String start = scanner.nextLine();
        System.out.print("Enter Destination: ");
        String dest = scanner.nextLine();
        System.out.print("Enter Date (YYYY-MM-DD): ");
        String date = scanner.nextLine();

        String sql = "SELECT t.TripNumber, toff.ScheduledStartTime, toff.ScheduledArrivalTime, " +
                "toff.DriverName, toff.BusID " +
                "FROM Trip t, TripOffering toff " +
                "WHERE t.TripNumber = toff.TripNumber " +
                "AND TRIM(t.StartLocationName) = TRIM(?) " +
                "AND TRIM(t.DestinationName) = TRIM(?) " +
                "AND toff.TripDate = ?";

        PreparedStatement ps = conn.prepareStatement(sql);

        ps.setString(1, start);
        ps.setString(2, dest);
        ps.setDate(3, java.sql.Date.valueOf(date));

        ResultSet rs = ps.executeQuery();
        System.out.println("\nTrip# | Start Time | Arrival Time | Driver | Bus");
        System.out.println("------------------------------------------------------");
        while (rs.next()) {
            System.out.println(rs.getInt("TripNumber") + " | " +
                    rs.getString("ScheduledStartTime") + " | " +
                    rs.getString("ScheduledArrivalTime") + " | " +
                    rs.getString("DriverName") + " | " +
                    rs.getInt("BusID"));
        }
        ps.close();
    }

    static void editTripOffering(Connection conn, Scanner scanner) throws SQLException {
        System.out.println("\n=== Edit Trip Offering ===");
        System.out.println("1. Delete a trip offering");
        System.out.println("2. Add a trip offering");
        System.out.println("3. Change driver");
        System.out.println("4. Change bus");
        System.out.print("Choose an option: ");

        int choice = scanner.nextInt();
        scanner.nextLine();

        if (choice == 1) {
            System.out.print("Enter Trip Number: ");
            int tripNum = scanner.nextInt(); scanner.nextLine();
            System.out.print("Enter Date (YYYY-MM-DD): ");
            String date = scanner.nextLine();
            System.out.print("Enter Scheduled Start Time: ");
            String startTime = scanner.nextLine();

            String sql = "DELETE FROM TripOffering WHERE TripNumber = ? " +
                    "AND TripDate = TO_DATE(?, 'YYYY-MM-DD') " +
                    "AND ScheduledStartTime = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, tripNum);
            ps.setString(2, date);
            ps.setString(3, startTime);
            ps.executeUpdate();
            System.out.println("Trip offering deleted.");
            ps.close();

        } else if (choice == 2) {
            boolean more = true;
            while (more) {
                System.out.print("Enter Trip Number: ");
                int tripNum = scanner.nextInt(); scanner.nextLine();
                System.out.print("Enter Date (YYYY-MM-DD): ");
                String date = scanner.nextLine();
                System.out.print("Enter Scheduled Start Time: ");
                String startTime = scanner.nextLine();
                System.out.print("Enter Scheduled Arrival Time: ");
                String arrivalTime = scanner.nextLine();
                System.out.print("Enter Driver Name: ");
                String driver = scanner.nextLine();
                System.out.print("Enter Bus ID: ");
                int busID = scanner.nextInt(); scanner.nextLine();

                String sql = "INSERT INTO TripOffering VALUES (?, TO_DATE(?, 'YYYY-MM-DD'), ?, ?, ?, ?)";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setInt(1, tripNum);
                ps.setString(2, date);
                ps.setString(3, startTime);
                ps.setString(4, arrivalTime);
                ps.setString(5, driver);
                ps.setInt(6, busID);
                ps.executeUpdate();
                System.out.println("Trip offering added.");
                ps.close();

                System.out.print("Add another trip offering? (yes/no): ");
                more = scanner.nextLine().equalsIgnoreCase("yes");
            }

        } else if (choice == 3) {
            System.out.print("Enter Trip Number: ");
            int tripNum = scanner.nextInt(); scanner.nextLine();
            System.out.print("Enter Date (YYYY-MM-DD): ");
            String date = scanner.nextLine();
            System.out.print("Enter Scheduled Start Time: ");
            String startTime = scanner.nextLine();
            System.out.print("Enter New Driver Name: ");
            String driver = scanner.nextLine();

            String sql = "UPDATE TripOffering SET DriverName = ? " +
                    "WHERE TripNumber = ? " +
                    "AND TripDate = TO_DATE(?, 'YYYY-MM-DD') " +
                    "AND ScheduledStartTime = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, driver);
            ps.setInt(2, tripNum);
            ps.setString(3, date);
            ps.setString(4, startTime);
            ps.executeUpdate();
            System.out.println("Driver updated.");
            ps.close();

        } else if (choice == 4) {
            System.out.print("Enter Trip Number: ");
            int tripNum = scanner.nextInt(); scanner.nextLine();
            System.out.print("Enter Date (YYYY-MM-DD): ");
            String date = scanner.nextLine();
            System.out.print("Enter Scheduled Start Time: ");
            String startTime = scanner.nextLine();
            System.out.print("Enter New Bus ID: ");
            int busID = scanner.nextInt(); scanner.nextLine();

            String sql = "UPDATE TripOffering SET BusID = ? " +
                    "WHERE TripNumber = ? " +
                    "AND TripDate = TO_DATE(?, 'YYYY-MM-DD') " +
                    "AND ScheduledStartTime = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, busID);
            ps.setInt(2, tripNum);
            ps.setString(3, date);
            ps.setString(4, startTime);
            ps.executeUpdate();
            System.out.println("Bus updated.");
            ps.close();
        }
    }

    static void displayStops(Connection conn, Scanner scanner) throws SQLException {
        System.out.print("Enter Trip Number: ");
        int tripNum = scanner.nextInt();
        scanner.nextLine();

        String sql = "SELECT t.TripNumber, t.StopNumber, t.SequenceNumber, t.DrivingTime, " +
                "s.StopAddress " +
                "FROM TripStopInfo t, Stop s " +
                "WHERE t.StopNumber = s.StopNumber " +
                "AND t.TripNumber = ? " +
                "ORDER BY t.SequenceNumber";

        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, tripNum);

        ResultSet rs = ps.executeQuery();
        System.out.println("\nTrip# | Stop# | Sequence | Driving Time | Address");
        System.out.println("------------------------------------------------------");
        while (rs.next()) {
            System.out.println(rs.getInt("TripNumber") + " | " +
                    rs.getInt("StopNumber") + " | " +
                    rs.getInt("SequenceNumber") + " | " +
                    rs.getString("DrivingTime") + " | " +
                    rs.getString("StopAddress"));
        }
        ps.close();
    }

    static void displayWeeklySchedule(Connection conn, Scanner scanner) throws SQLException {
        System.out.print("Enter Driver Name: ");
        String driver = scanner.nextLine();
        System.out.print("Enter Date (YYYY-MM-DD): ");
        String date = scanner.nextLine();

        String sql = "SELECT TripNumber, TripDate, ScheduledStartTime, ScheduledArrivalTime, BusID " +
                "FROM TripOffering " +
                "WHERE DriverName = ? " +
                "AND TripDate >= TO_DATE(?, 'YYYY-MM-DD') " +
                "AND TripDate < TO_DATE(?, 'YYYY-MM-DD') + 7";

        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, driver);
        ps.setString(2, date);
        ps.setString(3, date);

        ResultSet rs = ps.executeQuery();
        System.out.println("\nTrip# | Date | Start Time | Arrival Time | Bus");
        System.out.println("------------------------------------------------------");
        while (rs.next()) {
            System.out.println(rs.getInt("TripNumber") + " | " +
                    rs.getDate("TripDate") + " | " +
                    rs.getString("ScheduledStartTime") + " | " +
                    rs.getString("ScheduledArrivalTime") + " | " +
                    rs.getInt("BusID"));
        }
        ps.close();
    }

    static void addDriver(Connection conn, Scanner scanner) throws SQLException {
        System.out.print("Enter Driver Name: ");
        String name = scanner.nextLine();
        System.out.print("Enter Driver Telephone Number: ");
        String phone = scanner.nextLine();

        String sql = "INSERT INTO Driver VALUES (?, ?)";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, name);
        ps.setString(2, phone);
        ps.executeUpdate();
        System.out.println("Driver added.");
        ps.close();
    }

    static void addBus(Connection conn, Scanner scanner) throws SQLException {
        System.out.print("Enter Bus ID: ");
        int busID = scanner.nextInt(); scanner.nextLine();
        System.out.print("Enter Model: ");
        String model = scanner.nextLine();
        System.out.print("Enter Year: ");
        int year = scanner.nextInt(); scanner.nextLine();

        String sql = "INSERT INTO Bus VALUES (?, ?, ?)";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, busID);
        ps.setString(2, model);
        ps.setInt(3, year);
        ps.executeUpdate();
        System.out.println("Bus added.");
        ps.close();
    }

    static void deleteBus(Connection conn, Scanner scanner) throws SQLException {
        System.out.print("Enter Bus ID to delete: ");
        int busID = scanner.nextInt(); scanner.nextLine();

        String sql = "DELETE FROM Bus WHERE BusID = ?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, busID);
        ps.executeUpdate();
        System.out.println("Bus deleted.");
        ps.close();
    }

    static void recordActualData(Connection conn, Scanner scanner) throws SQLException {
        System.out.print("Enter Trip Number: ");
        int tripNum = scanner.nextInt(); scanner.nextLine();
        System.out.print("Enter Date (YYYY-MM-DD): ");
        String date = scanner.nextLine();
        System.out.print("Enter Scheduled Start Time: ");
        String startTime = scanner.nextLine();
        System.out.print("Enter Stop Number: ");
        int stopNum = scanner.nextInt(); scanner.nextLine();
        System.out.print("Enter Scheduled Arrival Time: ");
        String schedArrival = scanner.nextLine();
        System.out.print("Enter Actual Start Time: ");
        String actualStart = scanner.nextLine();
        System.out.print("Enter Actual Arrival Time: ");
        String actualArrival = scanner.nextLine();
        System.out.print("Enter Number of Passengers In: ");
        int passIn = scanner.nextInt(); scanner.nextLine();
        System.out.print("Enter Number of Passengers Out: ");
        int passOut = scanner.nextInt(); scanner.nextLine();

        String sql = "INSERT INTO ActualTripStopInfo VALUES (?, TO_DATE(?, 'YYYY-MM-DD'), ?, ?, ?, ?, ?, ?, ?)";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, tripNum);
        ps.setString(2, date);
        ps.setString(3, startTime);
        ps.setInt(4, stopNum);
        ps.setString(5, schedArrival);
        ps.setString(6, actualStart);
        ps.setString(7, actualArrival);
        ps.setInt(8, passIn);
        ps.setInt(9, passOut);
        ps.executeUpdate();
        System.out.println("Actual trip data recorded.");
        ps.close();
    }
}