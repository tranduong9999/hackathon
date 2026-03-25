import java.sql.*;
import java.math.BigDecimal;

public class TransferProcess {
    public void executeTransfer(String fromId, String toId, BigDecimal amount) {
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            
            conn.setAutoCommit(false);

            try {
                String sqlCheck = "SELECT Balance FROM Accounts WHERE AccountId = ?";
                PreparedStatement psCheck = conn.prepareStatement(sqlCheck);
                psCheck.setString(1, fromId);
                ResultSet rs = psCheck.executeQuery();
                
                if (rs.next()) {
                    BigDecimal balance = rs.getBigDecimal("Balance");
                    if (balance.compareTo(amount) < 0) {
                        System.out.println("Khong du tien!");
                        conn.rollback();
                        return;
                    }
                }

                CallableStatement cs = conn.prepareCall("{call sp_UpdateBalance(?, ?)}");
                
                cs.setString(1, fromId);
                cs.setBigDecimal(2, amount.negate());
                cs.execute();
                
                cs.setString(1, toId);
                cs.setBigDecimal(2, amount);
                cs.execute();

                conn.commit();
                System.out.println("Chuyen khoan thanh cong!");

                PreparedStatement psShow = conn.prepareStatement("SELECT * FROM Accounts");
                ResultSet rsFinal = psShow.executeQuery();
                while (rsFinal.next()) {
                    System.out.println(rsFinal.getString(1) + " | " + rsFinal.getBigDecimal(3));
                }

            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}