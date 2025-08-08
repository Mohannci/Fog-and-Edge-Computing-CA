package big_data;

import org.cloudbus.cloudsim.core.CloudSim;
import org.cloudbus.cloudsim.datacenters.Datacenter;
import org.cloudbus.cloudsim.network.topologies.BriteNetworkTopology;
import org.cloudbus.cloudsim.network.topologies.NetworkTopology;

import java.util.List;

public class NetworkConfig {

    public static void setup(CloudSim simulation, List<Datacenter> fogNodes, Datacenter cloudDC) {
        NetworkTopology topology = new BriteNetworkTopology();
        simulation.setNetworkTopology(topology);

        int idFog1 = (int) fogNodes.get(0).getId();
        int idFog2 = (int) fogNodes.get(1).getId();
        int idCloud = (int) cloudDC.getId();

        topology.addLink(idFog1, idFog2, 1000.0, 5.0);
        topology.addLink(idFog1, idCloud, 10000.0, 40.0);
        topology.addLink(idFog2, idCloud, 10000.0, 40.0);
    }
}

