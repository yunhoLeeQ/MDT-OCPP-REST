# LS ITC OCPP Azure Pipeline 구성 가이드

## Goal
Azure Pipeline으로 아래와 같은 CI/CD 구성
1. 새로운 코드가 Git Push 되면 Pipeline Run
1. 새로운 소스코드로 Docker Image 빌드
1. 빌드한 Docker Image를 ACR에 Push
1. ACR에 Push된 최신 이미지를 이용해 가상머신에 컨테이너 재생성

## 사전 준비

### 사전준비 - ACR
Azure 의 Docker 이미지 저장소

> 가이드의 ACR 구성
> * 레지스트리 이름 : ocppapp
> * Rest API 레포지토리 : rest / URI : ocppapp.azurecr.io/rest:latest
> * WebSocket Server 레포지토리 : ws / URI : ocppapp.azurecr.io/ws:latest

### 사전준비 - Docker HOST 가상 머신
가상머신에 WebSocket Server, Rest API Server가 각각의 Docker 컨테이너 형태로 배포할 것이기 때문에,   
Docker 컨테이너가 실행될 Docker Host로 Azure 가상머신이 필요하다.

> 가이드의 가상머신 구성
> * 네트워크 > 인바운드 포트 규칙
>   * Allow TCP/22 : SSH
>   * Allow TCP/9090 : WebSocket Server Listen
>   * Allow TCP/10000 : Rest API Server Listen
> * 연결을 위한 SSH Private Key 파일 생성
> * docker, azure-cli 설치

* 참고) 가상머신 생성후 연결
```shell
ssh -i {SSH Private Key 파일} {username}@{가상머신 IP}
```

* 참고) docker 설치
```shell
sudo apt update
sudo apt upgrade -y

# docker 설치
sudo apt install docker.io -y

# 부팅시 docker 자동 시작
sudo systemctl enable docker

# 사용자 docker 실행 permission 부여 
# TIP :: 재접속시에도 적용되도록 ~/.bashrc 마지막에 추가해두면 편하다
sudo chmod 666 /var/run/docker.sock

# TIP :: docker ps 출력 포멧 예시
# docker ps 명령어의 기본 출력내용은 너무 많은 정보가 출력되므로 필요한 정보만 출력하도록 포맷팅
docker ps -a --format 'table {{.ID}}\t{{.Names}}\t{{.Status}}\t{{.Ports}}'

# TIP :: 다음과 같이 alias를 적용하면 편하다
# 마찬가지로 ~/.bashrc 에 추가해두면 접속시마다 적용되므로 편하다
alias dockerps="docker ps -a --format 'table {{.ID}}\t{{.Names}}\t{{.Status}}\t{{.Ports}}'"
```

* 참고) azure-cli 설치
```shell
# azure-cli 설치
sudo apt install azure-cli -y

# azure-cli 설정
az configure

# azure-cli 인증
az login
```
### 사전준비 - Azure DevOps Project
> 가이드의 DevOps 구성
> * Organization : moderntechocpp
> * zone : East Asia
> * Project : ocpp [Private]

### 사전준비 - Azure Pipeline Environments - VM
Pipeline에서 배포에 사용할 가상머신을 DevOps Project에 구성한다

1. [좌측메뉴] Environment > Create environment 클릭
   <img src="./devops_environment1.PNG">
* Name : ocpp-vm
* Resource : Virtual machines 선택
* Next
2. Operation system을 Linux를 선택하고 Registration script를 가상머신에서 실행한다
   <img src="./devops_environment2.PNG">

> DevOps에서 가상머신과 상호작용 할 수 있도록
> 가상머신에 Agent를 설치하고 DevOps에 가상머신이 등록되고 연결되는 과정이 진행된다.

   ...
   <img src="./devops_environment5.PNG">
   ...
   <img src="./devops_environment3.PNG">
   ...
   <img src="./devops_environment4.PNG">

3. 실행하면 설치되는 경로에서 가상머신 재시작시에도 DevOps와 연동되도록 agent 설치 경로에서 다음 명령어를 실행한다

<img src="./devops_environment7.PNG">

```shell
# 서비스로 설치
sudo ./svc.sh install
# 서비스 실행
sudo ./svc.sh start
# DevOps와 가상머신 Agent의 연결상태 확인
sudo ./svc.sh status
```
<img src="./devops_environment6.PNG">

### 사전준비 - Azure DevOps Repos

> 가이드의 소스 Repository 구성
> * restapi : Rest API 소스
> * wsserver : WebSocket Server 소스

### 사전준비 - Azure DevOps ACR service connection 구성

1. ocpp 프로젝트 [좌하단] Project Settings 클릭
   <img src="./devops_serviceconn1.PNG">
2. Pipelines > Service connections 클릭 > Create service connection 클릭
   <img src="./devops_serviceconn2.PNG">
3. Docker Registry 선택하고 Next 클릭
   <img src="./devops_serviceconn3.PNG">
4. 구성되어있는 ACR을 선택하고 Save 클릭
* Registry Type : Azure Container Registry 선택
* Authentication Type : Service Principal 선택
* Subscription : Azure 구독 선택
* Azure container registry : ACR 선택. 가이드의 구성의 경우 위에서 명시했듯이 "ocppapp"
* Service connection name : ocppacr
* Security > Grant access permission to all pipelines 체크
* Save 클릭
  <img src="./devops_serviceconn4.PNG">

## Azure Pipeline 생성

[좌측메뉴] Pieplines > Pipelines 메뉴 이동 > Create Pipeline 클릭
<img src="./devops_pipe1.PNG">

### Connect & Select

Azure Repos Git 선택
<img src="./devops_pipe2.PNG">

구성되어있는 Repository에서 restapi 또는 wsserver 선택

> REST API, WebSocket server Pipeline은 각각 구성한다   
> REST API Pipeline을 만들때는 rest api를 선택한다   
> WebSocket Server Pipeline을 만들때는 wsserver를 선택한다

### Configure & Review

소스 Repository 루트에 azure-pipeline.yml 파일을 미리 작성해두었기 때문에,   
별다른 과정 없이 Pipeline 편집기 화면으로 이동되며, 우상단의 Run 버튼을 클릭하여 실행 해본다   
<img src="./devops_pipe3.PNG">

미리 작성해둔 azure-pipeline.yml 파일이 없거나,   
다른 구성이 필요한경우 직접 작성한다.

참고) 가이드 구성에서의 azure-pipeline.yml 내용
```yaml
# Agent Pool 설정 (Parallel 실행이 가능한 Agent Pool이 기본 Agent Pool이라면 생략 가능)
# Agent Pool을 지정하지 않으면 기본 Agent Pool에서 Pipeline이 실행된다.
# 이 때, 기본 Agent Pool은 Pipeline의 stage, job이 병렬 처리되는 Agent Pool로,
# Azure Pipeline의 병렬 처리 기능이 구매되어있지 않으면 실패한다.
# 작성된 Azure 구독은 체험판 구독으로, 병렬 처리 기능이 구매되지 않아, Self-hosted Agent Pool을 직접 구성하여 Pipeline을 테스트하느라 작성된 사양이다.
pool: $(pool)

# 소스 Repoistory 에서 Pipeline이 자동 실행될 branch 설정
trigger:
  - main

# 소스 Repository 유형. 동일 Azure DevOps 프로젝트 내의 Azure Repos 의 경우이기 때문에 "self"
resources:
  - repo: self

variables:
  pool: ocpp
  vmImageName: 'ubuntu-latest'

stages:
  - stage: Build
    pool: ocpp
    displayName: Build and Deploy stage
    jobs:
      - deployment:
        displayName: Build
        environment:
          # DevOps Pipeline의 environment로 등록,연결되어있는 가상머신 설정
          name: 'ocpp-vm'
          resourceType: VirtualMachine
        pool:
          name: $(pool)
          vmImage: $(vmImageName)
        strategy:
          rolling:
            maxParallel: 1
            preDeploy:
              steps:
                # 소스 Checkout
                - checkout: self
                  clean: true
                  path: '~/ocpprest'
                # ACR에 이미 push되어있는 과거버전 이미지 삭제
                - script: |
                    az acr repository delete --name ocppapp --image rest:latest -y --verbose || true
                  displayName: Delete exist ACR image
                # Pipeline 실행시점 소스로 Docker image를 빌드하고 ACR에 Push
                - task: Docker@2
                  displayName: Build and push an image to container registry
                  inputs:
                    command: buildAndPush
                    repository: 'rest'
                    dockerfile: 'Dockerfile'
                    containerRegistry: 'ocppacr'
                    tags: 'latest'
            deploy:
              steps:
                # 이미 실행중인 conatiner삭제, local에 cache되어있는 과거버전 이미지 삭제 후
                # ACR에서 최신 이미지(즉, 현재 실행중인 Pipeline 빌드에서 직전단계에 빌드하고 push한 ACR 이미지)를 pull하여 컨테이너 생성
                - script:  |
                    az acr login --name ocppapp || true
                    docker rm -f rest-server || true
                    docker image rm ocppapp.azurecr.io/rest:latest || true
                    docker run --pull always --restart always --name rest-server -d -p 10000:10000 --network ocpp -h rest-server -e OCPP_WEBSOCKETSERVER_HOST=ws-server -v /home/ubuntu/ocpplogs:/logs ocppapp.azurecr.io/rest:latest
                  displayName: Delete exist container_and_image AND Create container
```

### 동작 확인

Pipeline을 실행하면, Pipeline 조회 화면에서 진행상황을 볼 수 있다.
각 진행 단계를 선택하면 상세 출력 내용을 확인 할 수 있다.
<img src="./devops_pipe4.PNG">   
...    
<img src="./devops_pipe5.PNG">   
...

가상머신에서 Container와 Image가 방금 Pipeline 실행으로 생성되었는지 확인한다.
<img src="./devops_pipe6.PNG">

### WRAP UP

동일한 방법으로 Rest API, WebSocket Server 각각의 pipeline을 구성한다

# Production 고려사항

* 위의 azure-pipeline.yml 내용은 기본적인 CI/CD 를 위한 Pipeline 구성이며, 운영환경을 위한 고민은 녹아있지 않다.
   * 필요에 따라 작성되어 있는 azure-pipeline.yml을 수정해야 한다
* 병렬 빌드를 위한 Agent Pool 구성
   * CI/CD 민첩성을 고려하여 복수의 가상머신을 Agent Pool로 구성하고 병렬로 빌드가 진행하는 구성을 고려 할 수 있다
* 컨테이너 서버 이중화 구성
   * WebSocket Server, Rest API 각각에 대한 고가용성과 무중단 배포(rolling/canari 배포)를 위해
   * Docker Host 가상머신을 복수로 구성하고 rolling-update 또는 Canari 배포 전략 적용을 고려 할 수 있다.
* 전문 보안을 위한 HTTPS(TLS) 구성

