package big_data;

import org.cloudbus.cloudsim.brokers.DatacenterBrokerSimple;
import org.cloudbus.cloudsim.cloudlets.Cloudlet;
import org.cloudbus.cloudsim.cloudlets.CloudletSimple;
import org.cloudbus.cloudsim.core.CloudSim;
import org.cloudbus.cloudsim.datacenters.Datacenter;
import org.cloudbus.cloudsim.datacenters.DatacenterSimple;
import org.cloudbus.cloudsim.hosts.Host;
import org.cloudbus.cloudsim.hosts.HostSimple;
import org.cloudbus.cloudsim.resources.Pe;
import org.cloudbus.cloudsim.resources.PeSimple;
import org.cloudbus.cloudsim.schedulers.cloudlet.CloudletSchedulerTimeShared;
import org.cloudbus.cloudsim.schedulers.vm.VmSchedulerTimeShared;
import org.cloudbus.cloudsim.utilizationmodels.UtilizationModelDynamic;
import org.cloudbus.cloudsim.vms.Vm;
import org.cloudbus.cloudsim.vms.VmSimple;

import java.util.*;

public class FogSecureIoTSimulation {

    private static final int FOG_NODE_COUNT = 2;
    private static final int HOST_MIPS = 1000;
    private static final int CLOUDLET_PES = 2;
    private static final int VM_PES = 2;
    private static final int VM_MIPS = 1000;

    private static final double EDGE_POWER_WATTS = 50.0;
    private static final double CLOUD_POWER_WATTS = 100.0;

    private static final Random delayGenerator = new Random();

    public static void main(String[] args) {
        CloudSim simulation = new CloudSim();
        DatacenterBrokerSimple broker = new DatacenterBrokerSimple(simulation);
        Datacenter fogNode1 = createFogNode(simulation, "FogNode1", 16384, 400000, 40000);
        Datacenter fogNode2 = createFogNode(simulation, "FogNode2", 16384, 400000, 40000);
        Datacenter cloudNode = createCloudNode(simulation, "CloudNode", 32768, 800000, 80000);

        List<Vm> vmList = new ArrayList<>();
        Map<Vm, Double> vmPowerMap = new HashMap<>();

        Vm vm1 = new VmSimple(VM_MIPS, VM_PES).setRam(8192).setBw(4000).setSize(10000).setCloudletScheduler(new CloudletSchedulerTimeShared());
        Vm vm2 = new VmSimple(VM_MIPS, VM_PES).setRam(8192).setBw(4000).setSize(10000).setCloudletScheduler(new CloudletSchedulerTimeShared());
        Vm cloudVm = new VmSimple(VM_MIPS * 4, VM_PES).setRam(16384).setBw(8000).setSize(20000).setCloudletScheduler(new CloudletSchedulerTimeShared());

        vmList.add(vm1);
        vmList.add(vm2);
        vmList.add(cloudVm);

        broker.submitVmList(vmList);

        vmPowerMap.put(vm1, EDGE_POWER_WATTS);
        vmPowerMap.put(vm2, EDGE_POWER_WATTS);
        vmPowerMap.put(cloudVm, CLOUD_POWER_WATTS);

        List<Cloudlet> cloudletList = new ArrayList<>();
        Map<Cloudlet, Double> transmissionDelayMap = new HashMap<>();

        for (int i = 0; i < 6; i++) {
            int secureLength = (i % 2 == 0) ? 11200 : 12400;
            Cloudlet cl = new CloudletSimple(secureLength, CLOUDLET_PES).setUtilizationModel(new UtilizationModelDynamic(0.6));
            cloudletList.add(cl);
        }

        broker.submitCloudletList(cloudletList);

        for (int i = 0; i < cloudletList.size(); i++) {
            Cloudlet cl = cloudletList.get(i);
            boolean isSecure = cl.getLength() > 11200;

            
            double delay = isSecure
                    ? 2.0 + (3.0 * delayGenerator.nextDouble())   
                    : 0.1 + (0.9 * delayGenerator.nextDouble());  

            cl.setSubmissionDelay(delay);
            transmissionDelayMap.put(cl, delay);

            if (isSecure) {
                broker.bindCloudletToVm(cl, cloudVm);
            } else {
                if (i % FOG_NODE_COUNT == 0) broker.bindCloudletToVm(cl, vm1);
                else broker.bindCloudletToVm(cl, vm2);
            }
        }

        simulation.start();

        printResults(cloudletList, vmPowerMap, transmissionDelayMap);
    }

    private static void printResults(List<Cloudlet> cloudletList, Map<Vm, Double> vmPowerMap, Map<Cloudlet, Double> delayMap) {
        System.out.println("\n=== Simulation Results ===");
        System.out.printf("%-10s | %-8s | %-10s | %-12s | %-15s | %-15s\n", "Cloudlet", "Type", "VM", "Finish Time", "Energy Used (J)", "Delay (s)");
        System.out.println("----------------------------------------------------------------------------");

        for (Cloudlet cl : cloudletList) {
            Vm vm = cl.getVm();
            if (vm == null || cl.getFinishTime() <= 0) {
                System.out.printf("%-10d | %-8s | %-10s | %-12s | %-15s | %-15s\n", cl.getId(), "UNBOUND", "N/A", "N/A", "N/A", "N/A");
                continue;
            }

            double energyUsed = vmPowerMap.getOrDefault(vm, 0.0) * cl.getFinishTime();
            String type = cl.getLength() > 11200 ? "HTTPS" : "HTTP";
            String vmType = vm.getMips() > VM_MIPS ? "CLOUD" : "FOG";
            double delay = delayMap.getOrDefault(cl, 0.0);

            System.out.printf("%-10d | %-8s | %-10s | %-12.2f | %-15.2f | %-15.2f\n", cl.getId(), type, vmType, cl.getFinishTime(), energyUsed, delay);
        }

        double avgEdgeFinish = cloudletList.stream()
                .filter(cl -> cl.getVm() != null && cl.getVm().getMips() == VM_MIPS && cl.getFinishTime() > 0)
                .mapToDouble(Cloudlet::getFinishTime).average().orElse(0.0);
        double avgCloudFinish = cloudletList.stream()
                .filter(cl -> cl.getVm() != null && cl.getVm().getMips() > VM_MIPS && cl.getFinishTime() > 0)
                .mapToDouble(Cloudlet::getFinishTime).average().orElse(0.0);

        double avgEdgeDelay = cloudletList.stream()
                .filter(cl -> cl.getVm() != null && cl.getVm().getMips() == VM_MIPS && cl.getFinishTime() > 0)
                .mapToDouble(cl -> delayMap.getOrDefault(cl, 0.0)).average().orElse(0.0);
        double avgCloudDelay = cloudletList.stream()
                .filter(cl -> cl.getVm() != null && cl.getVm().getMips() > VM_MIPS && cl.getFinishTime() > 0)
                .mapToDouble(cl -> delayMap.getOrDefault(cl, 0.0)).average().orElse(0.0);

        System.out.println("\n=== Performance Metrics ===");
        System.out.printf("Average Edge Finish Time: %.2f s\n", avgEdgeFinish);
        System.out.printf("Average Cloud Finish Time: %.2f s\n", avgCloudFinish);
        System.out.printf("Average Edge Transmission Delay: %.2f s\n", avgEdgeDelay);
        System.out.printf("Average Cloud Transmission Delay: %.2f s\n", avgCloudDelay);
    }

    private static Datacenter createFogNode(CloudSim simulation, String name, int ram, long bw, long storage) {
        List<Host> hostList = new ArrayList<>();
        List<Pe> peList = Arrays.asList(new PeSimple(HOST_MIPS), new PeSimple(HOST_MIPS));
        Host host = new HostSimple(ram, bw, storage, peList).setVmScheduler(new VmSchedulerTimeShared());
        hostList.add(host);
        Datacenter dc = new DatacenterSimple(simulation, hostList);
        dc.setName(name);
        return dc;
    }

    private static Datacenter createCloudNode(CloudSim simulation, String name, int ram, long bw, long storage) {
        List<Host> hostList = new ArrayList<>();
        List<Pe> peList = Arrays.asList(new PeSimple(HOST_MIPS * 4), new PeSimple(HOST_MIPS * 4));
        Host host = new HostSimple(ram, bw, storage, peList).setVmScheduler(new VmSchedulerTimeShared());
        hostList.add(host);
        Datacenter dc = new DatacenterSimple(simulation, hostList);
        dc.setName(name);
        return dc;
    }
}
