
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.Calendar;
import java.util.Date;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/**
 *
 * @author HP
 */
public class EmpleadoManager {

    /*FORMATO:
    1- File codigos.emp
    int code - 4 bytes mantener
    
    2- Fiel empleados.emp
    int code
    String nombre
    double salario
    long fechaContratacion
    long fechaDespido*/
    //instancias para poder trabajar nuestro formato
    private RandomAccessFile rcods, remps;

    public EmpleadoManager() {
        try {
            File mf = new File("company");
            mf.mkdir(); //creamos la carpeta

            rcods = new RandomAccessFile("company/codigos.emp", "rw");
            remps = new RandomAccessFile("company/empleados.emp", "rw");

            //inicializar un dato para el archivo de codigo
            initCode();

        } catch (IOException e) {
            System.out.println("Error!");
        }
    }

    private void initCode() throws IOException {
        if (rcods.length() == 0) {
            rcods.writeInt(1);
        }
    }

    private int getCode() throws IOException {
        rcods.seek(0);
        int code = rcods.readInt();
        rcods.seek(0);
        rcods.writeInt(code + 1);
        return code;
        /*seek, read, write - puntero - mueven el puntero y nos permite manipular*/
    }

    public void addEmployee(String nombre, double salario) throws IOException {
        remps.seek(remps.length());
        int code = getCode();
        remps.writeInt(code);
        remps.writeUTF(nombre);
        remps.writeDouble(salario);
        remps.writeLong(Calendar.getInstance().getTimeInMillis());
        remps.writeLong(0);

        //crear folder propio del empleado
        createEmployeeFolder(code);

    }

    private String employeeFolder(int code) {
        return "company/empleado.emp" + code;
    }

    //crear el archivo de ventas
    private RandomAccessFile salesFileFor(int code) throws IOException {
        String dirPadre = employeeFolder(code); //con esto damos a entender cual es la direccion, y asi se guardarian las ventas de cada empleado
        int year = Calendar.getInstance().get(Calendar.YEAR);
        String dir = dirPadre + "/ventas" + year + ".emp"; //formato de la carpeta de ventas
        return new RandomAccessFile(dir, "rw");
    }

    /*FORMATO ARCHIVO VENTAS:
    VentasYear.emp
    double saldo
    boolean estadoPago - por mes*/
    private void createYearSaleFileFor(int code) throws IOException {
        RandomAccessFile rventas = salesFileFor(code);
        if (rventas.length() == 0) { //validamos que el archivo este vacio
            for (int mes = 0; mes < 12; mes++) {
                rventas.writeDouble(0); //inicializamos que cada mes contenga 0
                rventas.writeBoolean(false);
            }
        }
    }

    private void createEmployeeFolder(int code) throws IOException {
        //crear el folder y el archivo de las ventas del año
        File dir = new File(employeeFolder(code));
        dir.mkdir();
        createYearSaleFileFor(code);
    }

    public void employeeList() throws IOException {
        remps.seek(0); //para buscar lo que estamos, en este caso serian los empleados
        while (remps.getFilePointer() < remps.length()) {
            int code = remps.readInt();
            String nombre = remps.readUTF();
            double salario = remps.readDouble();
            Date fecha = new Date(remps.readLong());
            if (remps.readLong() == 0) {
                System.out.println(nombre + " | " + code + " | " + salario + ": $ | " + fecha);
            }
        }
    }

    //validamos si esta activo el empleado
    private boolean isEmployeeActive(int code) throws IOException {
        remps.seek(0);
        while (remps.getFilePointer() < remps.length()) {
            int codigo = remps.readInt();
            long pos = remps.getFilePointer();
            remps.readUTF();
            remps.skipBytes(16);
            if (remps.readLong() == 0 && codigo == code) {
                remps.seek(pos);
                return true;
            }
        }
        return false;
    }

    //despedir al empleado
    public boolean fireEmployee(int code) throws IOException {
        if (isEmployeeActive(code)) {
            String nombre = remps.readUTF();
            remps.skipBytes(16);
            remps.writeLong(new Date().getTime());
            System.out.println("Despidiendo a: " + nombre);
            return true;
        }
        return false;
    }

    //agregarle ventas al empleado
    public void addSaleTo(int code, double venta) throws IOException {
        if (isEmployeeActive(code)) {
            RandomAccessFile sales = salesFileFor(code);
            int pos = Calendar.getInstance().get(Calendar.MONTH) * 9;
            sales.seek(pos);
            double monto = sales.readDouble();
            sales.seek(pos);
            sales.writeDouble(monto + venta);
            System.out.println("Venta de: $" + venta + " agregada.");
        }
    }

    //billsFileFor
    private RandomAccessFile billsFileFor(int code) throws IOException {
        String folder = employeeFolder(code);
        String ruta = folder + "/recibos.emp";
        return new RandomAccessFile(ruta, "rw");
    }

    //pay employee
    public void payEmployee(int code) throws IOException {
        if (!isEmployeeActive(code) || isEmployeePayed(code)) {
            System.out.println("No se pudo pagar");
            return;
        }

        Calendar dato = Calendar.getInstance();
        int mes = dato.get(Calendar.MONTH);
        int year = dato.get(Calendar.YEAR);

        RandomAccessFile sales = salesFileFor(code);
        sales.seek(mes * 9);
        double ventasMes = sales.readDouble();

        String nombre = remps.readUTF();
        double salarioBase = remps.readDouble();

        double sueldo = salarioBase + (ventasMes * 0.10);
        double deduccion = sueldo * 0.035;
        double total = sueldo - deduccion;

        RandomAccessFile bills = billsFileFor(code);
        bills.seek(bills.length());
        bills.writeLong(dato.getTimeInMillis());
        bills.writeDouble(sueldo);
        bills.writeDouble(deduccion);
        bills.writeInt(year);
        bills.writeInt(mes);

        sales.seek((mes * 9) + 8);
        sales.writeBoolean(true);
        System.out.println("Empleado: " + nombre + " se le a pagado: Lps. " + total);
    }

    public boolean isEmployeePayed(int code) throws IOException {
        RandomAccessFile sales = salesFileFor(code);
        int mesActual = Calendar.getInstance().get(Calendar.MONTH);
        sales.seek((mesActual * 9) + 8);
        return sales.readBoolean();
    }

    public void printEmployee(int code) throws IOException {
        if (isEmployeeActive(code)) {
            String nombre = remps.readUTF();
            double salario = remps.readDouble();
            Date fechaContrato = new Date(remps.readLong());

            System.out.println("Codigo: " + code);
            System.out.println("Nombre: " + nombre);
            System.out.println("Salario: " + salario);
            System.out.println("Fecha de contratacion: " + fechaContrato);

            System.out.println("--- Ventas del año actual ---");
            RandomAccessFile sales = salesFileFor(code);
            double totalAnual = 0;
            for (int i = 0; i < 12; i++) {
                sales.seek(i * 9);
                double ventas = sales.readDouble();
                totalAnual += ventas;
                System.out.println("Mes " + (i + 1) + " : " + ventas);
            }
            System.out.println("Total de ventas del año: " + totalAnual);

            RandomAccessFile bills = billsFileFor(code);
            long totalPagos = bills.length() / 32;
            System.out.println("Total de pagos realizados: " + totalPagos);

        } else {
            System.out.println("Empleado no existe o está inactivo.");
        }
    }
}
