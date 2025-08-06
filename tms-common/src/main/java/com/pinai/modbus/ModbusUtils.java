package com.pinai.modbus;

import com.serotonin.modbus4j.BatchRead;
import com.serotonin.modbus4j.BatchResults;
import com.serotonin.modbus4j.ModbusFactory;
import com.serotonin.modbus4j.ModbusMaster;
import com.serotonin.modbus4j.code.DataType;
import com.serotonin.modbus4j.exception.ErrorResponseException;
import com.serotonin.modbus4j.exception.IllegalFunctionException;
import com.serotonin.modbus4j.exception.ModbusInitException;
import com.serotonin.modbus4j.exception.ModbusTransportException;
import com.serotonin.modbus4j.ip.IpParameters;
import com.serotonin.modbus4j.locator.BaseLocator;
import com.serotonin.modbus4j.msg.ReadHoldingRegistersRequest;
import com.serotonin.modbus4j.msg.ReadHoldingRegistersResponse;
import com.serotonin.modbus4j.sero.messaging.WaitingRoomException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;

/**
 * [Modbus工具类]
 *
 * @author ljzhong
 * @date 2022/12/09/9:35
 */
@Component
@Slf4j
public class ModbusUtils {

    private static final int SLAVE_ID = 1;

    /**
     * 工厂。
     */
    static ModbusFactory modbusFactory;

    static {
        if (modbusFactory == null) {
            modbusFactory = new ModbusFactory();
        }
    }

    /**
     * 获取master
     *
     * @return
     * @throws ModbusInitException
     */
    public static ModbusMaster getMaster(String host, int port) throws ModbusInitException {
        IpParameters params = new IpParameters();
        params.setHost(host);
        params.setPort(port);
        //这个属性确定了协议帧是否是通过tcp封装的RTU结构，采用modbus tcp/ip时，要设为false, 采用modbus rtu over tcp/ip时，要设为true
//        params.setEncapsulated(false);
        // 参数1：IP和端口信息 参数2：保持连接激活
        ModbusMaster master = modbusFactory.createTcpMaster(params, true);// TCP 协议
        try {
            //设置超时时间
            master.setTimeout(1000);
            //设置重连次数
            master.setRetries(3);
            log.info("Starting  '" + host + "'  Modbus master...");
            //初始化
            master.init();
            log.info("'" + host + "'  Modbus master started!");
        } catch (ModbusInitException e) {
            e.printStackTrace();
        }
        return master;
    }

    /**
     * 读取[01 Coil Status 0x]类型 开关数据
     *
     * @param slaveId slaveId
     * @param offset  位置
     * @return 读取值
     * @throws ModbusTransportException 异常
     * @throws ErrorResponseException   异常
     * @throws ModbusInitException      异常
     */
    public static Boolean readCoilStatus(ModbusMaster master, int slaveId, int offset)
            throws ModbusTransportException, ErrorResponseException, ModbusInitException {
        // 01 Coil Status
        BaseLocator<Boolean> loc = BaseLocator.coilStatus(slaveId, offset);
        Boolean value = master.getValue(loc);
        return value;
    }

    /**
     * 读取[02 Input Status 1x]类型 开关数据
     *
     * @param slaveId
     * @param offset
     * @return
     * @throws ModbusTransportException
     * @throws ErrorResponseException
     * @throws ModbusInitException
     */
    public static Boolean readInputStatus(ModbusMaster master, int slaveId, int offset)
            throws ModbusTransportException, ErrorResponseException, ModbusInitException {
        // 02 Input Status
        BaseLocator<Boolean> loc = BaseLocator.inputStatus(slaveId, offset);
        Boolean value = master.getValue(loc);
        return value;
    }

    /**
     * 读取[03 Holding Register类型 2x]模拟量数据
     *
     * @param slaveId  slave Id
     * @param offset   位置
     * @param dataType 数据类型,来自com.serotonin.modbus4j.code.DataType
     * @return
     * @throws ModbusTransportException 异常
     * @throws ErrorResponseException   异常
     * @throws ModbusInitException      异常
     */
    public static Number readHoldingRegister(ModbusMaster master, int slaveId, int offset, int dataType)
            throws ModbusTransportException, ErrorResponseException, ModbusInitException {
        // 03 Holding Register类型数据读取
        BaseLocator<Number> loc = BaseLocator.holdingRegister(slaveId, offset, dataType);
        Number value = master.getValue(loc);
        return value;
    }

    /**
     * 读取保持寄存器数据
     * 功能码为：03 读取保持寄存器的数据,可以读写的数字类型(4x)---40001 至 4xxxx – 保持寄存器
     *
     **举例子说明：S7-200
     Smart PLC中，设置  [HoldStr~]=&VB1000;则对应的保持寄存器地址为VW1000\VW1002\VW10004
     **在java中对应的address为：0、1、2
     * @param slaveId slave Id-从站编号-自行约定
     * @param offset  位置
     * @param numberOfBits numberOfRegisters 寄存器个数  每个寄存器表示一个16位无符号整数 相当于一个short
     */
    public static short[] readHoldingRegisterNEW(ModbusMaster master,int slaveId, int offset, int numberOfBits)
            throws ModbusTransportException, ErrorResponseException, ModbusInitException {
        ReadHoldingRegistersRequest request = new ReadHoldingRegistersRequest(slaveId, offset, numberOfBits);
        ReadHoldingRegistersResponse response = (ReadHoldingRegistersResponse) master.send(request);
        return response.getShortData();
    }

    /**
     * 读取[04 Input Registers 3x]类型 模拟量数据
     *
     * @param slaveId  slaveId
     * @param offset   位置
     * @param dataType 数据类型,来自com.serotonin.modbus4j.code.DataType
     * @return 返回结果
     * @throws ModbusTransportException 异常
     * @throws ErrorResponseException   异常
     * @throws ModbusInitException      异常
     */
    public static Number readInputRegisters(ModbusMaster master, int slaveId, int offset, int dataType)
            throws ModbusTransportException, ErrorResponseException, ModbusInitException {
        // 04 Input Registers类型数据读取
        BaseLocator<Number> loc = BaseLocator.inputRegister(slaveId, offset, dataType);
        Number value = master.getValue(loc);
        return value;
    }

    /**
     * 批量读取[03 Holding Register类型 2x]使用方法
     *
     * @throws ModbusTransportException
     * @throws ErrorResponseException
     * @throws ModbusInitException
     */
    public static Map<Integer, Integer> batchRead(ModbusMaster master, int[] args) {
        Map<Integer, Integer> map = new HashMap<>();
        try {
            BatchRead<Integer> batch = new BatchRead<Integer>();
            for (int i : args) {
                batch.addLocator(i, BaseLocator.holdingRegister(SLAVE_ID, i, DataType.TWO_BYTE_INT_UNSIGNED));
            }
            batch.setContiguousRequests(false);
            BatchResults<Integer> results = master.send(batch);
            for (int i : args) {
                map.put(i, (int) results.getValue(i));
            }
        } catch (Exception e) {
            System.out.println("error:" + e);
        }
        return map;
    }

    /**
     * 写入
     *
     * @param offset 位置
     * @param value  值
     */
    public static void write(ModbusMaster master, int offset, int value) {
        try {
            BaseLocator<Number> locator = BaseLocator.holdingRegister(SLAVE_ID, offset, DataType.TWO_BYTE_INT_UNSIGNED);
            master.setValue(locator, value);
        } catch (Exception e) {
            System.out.println("error:" + e);
        }
    }

    /**
     * 测试
     *
     * @param args
     */
    public static void main(String[] args) {
        try {
            String HOST = "192.168.210.32";
            int PORT = 9009;
            ModbusMaster modbusMaster = ModbusUtils.getMaster(HOST, PORT);
            short[] orangeButton = ModbusUtils.readHoldingRegisterNEW(modbusMaster, 2, 3, 10);
            for (int value : orangeButton) {
                System.out.println(" Value: " + value);
            }
            System.out.println("按钮值为" + orangeButton);
            Number orangeButton1 = ModbusUtils.readHoldingRegister(modbusMaster, 2, 3, DataType.TWO_BYTE_INT_UNSIGNED);
            System.out.println("按钮值为" + orangeButton1);
            // 03测试
//            Number v0 = readHoldingRegister(1, 0, DataType.TWO_BYTE_INT_UNSIGNED);
//            Number v1 = readHoldingRegister(1, 1, DataType.TWO_BYTE_INT_UNSIGNED);
//            Number v2 = readHoldingRegister(1, 2, DataType.TWO_BYTE_INT_UNSIGNED);
//            Number v3 = readHoldingRegister(1, 3, DataType.TWO_BYTE_INT_UNSIGNED);
//            Number v4 = readHoldingRegister(1, 4, DataType.TWO_BYTE_INT_UNSIGNED);
//            Number v5 = readHoldingRegister(1, 5, DataType.TWO_BYTE_INT_UNSIGNED);
//            Number v6 = readHoldingRegister(1, 6, DataType.TWO_BYTE_INT_UNSIGNED);
//            Number v7 = readHoldingRegister(1, 7, DataType.TWO_BYTE_INT_UNSIGNED);
//            Number v8 = readHoldingRegister(1, 8, DataType.TWO_BYTE_INT_UNSIGNED);
//            Number v9 = readHoldingRegister(1, 9, DataType.TWO_BYTE_INT_UNSIGNED);
//            System.out.println("v1:" + v1);
//            System.out.println("v2:" + v2);
//            System.out.println("v3:" + v3);
//            System.out.println("v4:" + v4);
//            System.out.println("v5:" + v5);
//            System.out.println("v6:" + v6);
//            System.out.println("v7:" + v7);
//            System.out.println("v8:" + v8);
//            System.out.println("v9:" + v9);

            // 批量读取
//            int [] ints = {0,1,2,3,4,5,6,7,8,9};
//            Map<Integer,Integer> map = batchRead(ints);
//            for(int i : map.keySet()){
//                System.out.println("key:"+i+" value:"+map.get(i));
//            }

            // 写入
//            ModbusUtils.write(modbusMaster, 5, 5);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
