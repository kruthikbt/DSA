package Bit_Manupulation;

public class clear {
    public static void main(String[] args) {
        int n=5;
        int pos =2;
        int bitMask = 1<<pos;

        int notBitMask = ~(bitMask);  // NOT of bitMask
        int newNumber = notBitMask & n;
        System.out.println(newNumber);
    }
}
