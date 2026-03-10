
import java.io.IOException;
import java.util.Scanner;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/**
 *
 * @author HP
 */
public class Empresa {

    public static void main(String[] args) {

        Scanner lea = new Scanner(System.in);
        EmpleadoManager emp = new EmpleadoManager();
        int opc = 0;

        do {
            try {
                System.out.println("\n******** MENU PRINCIPAL ********");
                System.out.println("1- Agregar empleado");
                System.out.println("2- Listar NO despedido");
                System.out.println("3- Agregar venta de empleado");
                System.out.println("4- Pagar empleado");
                System.out.println("5- Despedir empleado");
                System.out.println("6- Reporte del empleado");
                System.out.println("7- Salir");
                System.out.print("Escoja una opcion: ");
                opc = lea.nextInt();

                switch (opc) {
                    case 1:
                        System.out.print("Nombre del empleado: ");
                        lea.nextLine(); 
                        String nombre = lea.nextLine();
                        System.out.print("Salario base: ");
                        double salario = lea.nextDouble();
                        emp.addEmployee(nombre, salario);
                        System.out.println("Empleado agregado exitosamente.");
                        break;

                    case 2:
                        System.out.println("--- Lista de Empleados ---");
                        emp.employeeList();
                        break;

                    case 3:
                        System.out.print("Codigo del empleado: ");
                        int codVenta = lea.nextInt();
                        System.out.print("Monto de la venta: ");
                        double venta = lea.nextDouble();
                        emp.addSaleTo(codVenta, venta);
                        break;

                    case 4:
                        System.out.print("Codigo del empleado a pagar: ");
                        int codPago = lea.nextInt();
                        emp.payEmployee(codPago);
                        break;

                    case 5:
                        System.out.print("Codigo del empleado a despedir: ");
                        int codDespido = lea.nextInt();
                        if (emp.fireEmployee(codDespido)) {
                            System.out.println("Proceso de despido completado.");
                        } else {
                            System.out.println("No se pudo despedir (empleado no encontrado o ya inactivo).");
                        }
                        break;

                    case 6:
                        System.out.print("Codigo del empleado para reporte: ");
                        int codReporte = lea.nextInt();
                        emp.printEmployee(codReporte);
                        break;

                    case 7:
                        System.out.println("Adios :)");
                        break;

                    default:
                        System.out.println("Opcion no valida.");
                }
            } catch (IOException e) {
                System.out.println("Error en los archivos: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Error: Ingrese un dato valido.");
                lea.nextLine();
            }

        } while (opc != 7);

    }

}

