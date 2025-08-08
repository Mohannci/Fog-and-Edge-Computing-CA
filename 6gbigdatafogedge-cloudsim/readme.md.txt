# IoT-Based Big Data Secure Management in the Fog Over a 6G Wireless Network

This simulation explores a hybrid Fog-Cloud approach for managing secure IoT data transmissions, designed with the future of 6G wireless communication in mind. The system dynamically allocates HTTP and HTTPS tasks across Fog and Cloud nodes while analyzing performance factors such as delay and energy efficiency.

Built using *Java 1.8* and the *CloudSim Plus v4.3.1* simulation framework, this project models a realistic big data offloading scenario using modular Java classes and a simplified network topology.

---

## Overview of Components

The simulation logic is distributed across the following classes (all placed under the big_data package):

- *FogSecureIoTSimulation.java*: Coordinates datacenter creation, VM setup, cloudlet generation, and task execution.
- *NetworkConfig.java*: Defines the communication links and delay parameters between Fog nodes and the Cloud.
- *SecureCloudletFactory.java*: Constructs a list of secure (HTTPS) and non-secure (HTTP) cloudlets with variable encryption overheads.

---

## Setting Up the Simulation

To run this project on your local machine:

1. Ensure Maven and Java 1.8 are installed.
2. Open *Eclipse IDE (2020-03 or newer)*.
3. Select: File > Import > Maven > Existing Maven Projects.
4. Locate your project folder and complete the import.

Once the import is complete, locate FogSecureIoTSimulation.java in the big_data package and run it as a *Java Application*.

---

## What the Simulation Demonstrates

When executed, the simulation prints a summary of:

- Each task's type (HTTP or HTTPS), the assigned VM (Fog or Cloud), energy consumed, and delay incurred.
- Average delay and execution time across Fog vs Cloud environments.
- The impact of offloading strategies on system responsiveness and energy usage.

This analysis highlights the benefits of leveraging Fog computing for latency-sensitive or lightweight tasks while reserving the Cloud for more compute-intensive secure workloads.

---

## System Requirements

To build and run this simulation, the following are required:

- Java 1.8 SDK
- CloudSim Plus version 4.3.1
- Eclipse IDE (tested with version 2020-03)
- Maven (for dependency and build management)

---

## Keywords

IoT · Fog Computing · CloudSim · Big Data · 6G Networks · Secure Offloading · HTTPS · Delay-Aware Systems