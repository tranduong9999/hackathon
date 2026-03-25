import java.math.BigDecimal;

public class Main {
    public static void main(String[] args) {
        TransferProcess process = new TransferProcess();
        process.executeTransfer("ACC01", "ACC02", new BigDecimal("500"));
    }
}