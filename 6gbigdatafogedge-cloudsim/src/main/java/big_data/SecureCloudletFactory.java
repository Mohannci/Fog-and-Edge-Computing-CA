package big_data;

import org.cloudbus.cloudsim.cloudlets.Cloudlet;
import org.cloudbus.cloudsim.cloudlets.CloudletSimple;
import org.cloudbus.cloudsim.utilizationmodels.UtilizationModelDynamic;

import java.util.ArrayList;
import java.util.List;

public class SecureCloudletFactory {

    public static List<Cloudlet> createSecureCloudlets(int count, int baseLength, int pes) {
        List<Cloudlet> list = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            int encryption = (i % 2 == 0) ? 600 : 1200;  
            int decryption = (i % 2 == 0) ? 600 : 1200;

            int secureLength = baseLength + encryption + decryption;
            Cloudlet cl = new CloudletSimple(secureLength, pes);
            cl.setUtilizationModel(new UtilizationModelDynamic(0.6));
            list.add(cl);
        }
        return list;
    }
}
