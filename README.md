

# KMTDZ区块链应用

## 项目简介

KMTDZ区块链应用是一个基于Java Spring Boot的区块链DApp服务，专注于ERC20代币和ETH的转账、管理功能。该项目集成了Web3j区块链开发库，实现了钱包创建、余额查询、转账交易、委托授权等核心区块链功能。

## 主要功能

### 1. 钱包管理
- 创建新钱包（支持密码保护）
- 查询账户余额（代币和ETH）
- 获取账户ETH余额

### 2. 转账功能
- ETH转账
- ERC20代币转账
- 批量转账详情记录

### 3. 委托转账（核心功能）
- 授权第三方账户代理转账
- 查询授权余额
- 执行委托转账交易

### 4. 消息队列集成
- RabbitMQ异步消息处理
- 死信队列支持
- 交易记录持久化

## 技术栈

- **后端框架**: Spring Boot + Dubbo
- **区块链开发**: Web3j
- **数据库**: MongoDB
- **消息队列**: RabbitMQ
- **构建工具**: Maven

## API接口说明

| 接口地址 | 方法 | 功能说明 |
|---------|------|---------|
| `/blockChain/createWallet` | POST | 创建钱包 |
| `/blockChain/getAccountBalance` | POST | 查询代币余额 |
| `/blockChain/getAccountBalanceETH` | POST | 查询ETH余额 |
| `/blockChain/transfer` | POST | 代币转账 |
| `/blockChain/transferETH` | POST | ETH转账 |
| `/blockChain/approveBalance` | POST | 授权委托 |
| `/blockChain/queryApproveBalance` | POST | 查询授权余额 |
| `/blockChain/transferFromAllowance` | POST | 执行委托转账 |

## 委托转账机制详解

### 业务场景
A账户有10000个代币，B账户和C账户余额均为0。现需要A委托B向C转账100个代币。

### 实现步骤

1. **授权阶段**：A账户调用`approve`方法授权B账户
   ```
   A账户执行：approve(B账户, 100个代币)
   结果：_allowed[A][B] = 100
   ```

2. **执行转账**：B账户调用`transferFrom`方法完成转账
   ```
   B账户执行：transferFrom(A账户, C账户, 100个代币)
   注意事项：
   - 实际发送方为B账户
   - Gas费用从B账户扣除
   - 转账金额必须小于_allowed[A][B]的余额
   ```

### 核心原理
委托转账本质上是A将代币转入C账户，但交易由B账户发起和签名。这种机制适用于：
- 自动化代币分发
- 多级代理转账
- 第三方代付场景

## 快速开始

### 环境要求
- JDK 1.8+
- MongoDB
- RabbitMQ
- 以太坊节点连接（可通过配置文件指定）

### 配置文件
项目支持通过`application.properties`和`erc20.*`配置项进行定制：

```properties
erc20.contractAddress=合约地址
erc20.keystorePath=密钥库路径
erc20.masterAccount=主账户地址
erc20.distributionAccount=分发账户地址
erc20.workshopAccount=工作账户地址
erc20.wxAccount=微信账户地址
```

### 部署步骤
1. 克隆代码仓库
2. 修改配置文件中的区块链节点地址和MongoDB连接信息
3. 执行`mvn clean package`打包
4. 运行`java -jar target/*.jar`

## 数据持久化

项目使用MongoDB存储以下数据：
- 账户信息（bc_account）
- ETH转账记录（bc_ETH_record）
- 代币转账记录（bc_transfer_record）
- 授权记录（bc_approve_record）
- 授权交易记录（bc_approve_transaction_record）
- 转账详情（bc_payer/Payee_*_details）

## 事件监听

系统支持监听以下区块链事件：
- TransferEventResponse：转账事件
- ApprovalEventResponse：授权事件
- BurnEventResponse：销毁事件
- MintEventResponse：铸造事件
- Lock/UnlockEventResponse：锁定/解锁事件
- Freeze/UnfreezeEventResponse：冻结/解冻事件
- Pause/UnpauseEventResponse：暂停/恢复事件

## License

本项目遵循开源协议，具体许可信息请参阅LICENSE文件。