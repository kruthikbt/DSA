package Bit_Manupulation;

import java.util.Scanner;

public class update {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n =5; //0101-|- 0010 == 0111 = 7
        int pos  =1;
        System.out.println("Enter the operator whose value sholud be manupulated 0 or 1");
        int oper = sc.nextInt();
        int bitMask =1<<pos;
        // opertor = 1 set bit , oper = 0 set bit 
        if(oper == 1){
            
            int newNumber = bitMask | n;
            System.out.println(newNumber);
        }
        else{
            int newBitMask = ~(bitMask); //~(0010)= 1101 & 0101 = 0001 = (1)
            int newnumber1 = newBitMask & n;
            System.out.println(newnumber1);

            sc.close();

        }
        


    }
}
