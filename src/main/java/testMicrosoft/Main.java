package testMicrosoft;

import java.util.Arrays;

public class Main {
    // find the count of longest common sunsequence number
    static void main() {
        int a[]=  {2,6,1,7,4,5,3};

        Arrays.sort(a);
        int pre=a[0];
        int currentCounter=1;
        int ans=1;
        for(int i=1;i<a.length;i++){
            if(a[i]==pre+1){
                currentCounter++;
                ans= Math.max(ans,currentCounter);
            }else{
                currentCounter=1;
            }
            pre=a[i];
        }

        System.out.println(ans);

    }
}
