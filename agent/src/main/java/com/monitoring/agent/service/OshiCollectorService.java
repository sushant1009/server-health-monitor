package com.monitoring.agent.service;

import com.monitoring.agent.dto.ProcessMetricDto;
import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;
import oshi.hardware.GlobalMemory;
import oshi.software.os.OSFileStore;
import oshi.software.os.OSProcess;
import oshi.software.os.OperatingSystem;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class OshiCollectorService {

    private final SystemInfo systemInfo = new SystemInfo();
    private long[] prevTicks;

    public synchronized double cpuUsagePercent() {
        CentralProcessor processor = systemInfo.getHardware().getProcessor();
        if (prevTicks == null) {
            prevTicks = processor.getSystemCpuLoadTicks();
            return 0.0;
        }
        double usage = processor.getSystemCpuLoadBetweenTicks(prevTicks) * 100.0;
        prevTicks = processor.getSystemCpuLoadTicks();
        return Math.max(0.0, Math.min(100.0, usage));
    }

    public double memoryUsagePercent() {
        GlobalMemory memory = systemInfo.getHardware().getMemory();
        return ((double) (memory.getTotal() - memory.getAvailable()) / memory.getTotal()) * 100.0;
    }

    public double diskUsagePercent() {
        List<OSFileStore> fileStores = systemInfo.getOperatingSystem().getFileSystem().getFileStores();
        if (fileStores.isEmpty()) {
            return 0.0;
        }

        long total = 0L;
        long used = 0L;
        for (OSFileStore fileStore : fileStores) {
            fileStore.updateAttributes();
            total += Math.max(fileStore.getTotalSpace(), 0);
            used += Math.max(fileStore.getTotalSpace() - fileStore.getUsableSpace(), 0);
        }
        if (total == 0L) {
            return 0.0;
        }
        return ((double) used / total) * 100.0;
    }

    public List<ProcessMetricDto> topCpuProcesses(int limit) {
        OperatingSystem os = systemInfo.getOperatingSystem();
        List<OSProcess> processes = os.getProcesses(null, OperatingSystem.ProcessSorting.CPU_DESC, Math.max(5, limit));
        return processes.stream()
                .sorted(Comparator.comparingDouble(OSProcess::getProcessCpuLoadCumulative).reversed())
                .limit(limit)
                .map(p -> new ProcessMetricDto(
                        p.getProcessID(),
                        p.getName(),
                        p.getProcessCpuLoadCumulative() * 100.0,
                        p.getResidentSetSize()))
                .toList();
    }
}
