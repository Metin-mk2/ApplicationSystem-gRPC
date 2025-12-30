package de.tub.grpc.Server;

import com.google.protobuf.Descriptors;
import de.tub.Assignment2Grpc;
import de.tub.Assignment2OuterClass;
import de.tub.grpc.auth.AuthEncoder;
import io.grpc.*;

import java.util.Scanner;
import io.grpc.stub.StreamObserver;
import lombok.SneakyThrows;
import client2server.Client2ServerGrpc;
import client2server.Client2ServerOuterClass;



public class MyServer{

    static final String target = "34.32.36.165:8080";
    static final String isisEmail = "metin.karaguelle@campus.tu-berlin.de";
    static final String isisMatrikelNr = "497071";
    static final String authString = AuthEncoder.generateAuthString(isisEmail, isisMatrikelNr);

    @SneakyThrows
    public static void main(String[] args) {
        Server localServer = ServerBuilder.forPort(8080).addService(new MyServerImpl())
                .build()
                .start();

        localServer.awaitTermination();
    }


    public static class MyServerImpl extends Client2ServerGrpc.Client2ServerImplBase{
        public void serverCall(Client2ServerOuterClass.CreateCharacterRequest request, StreamObserver<Client2ServerOuterClass.CreateCharacterResponse> responseObserver){
             ManagedChannel channel = Grpc.newChannelBuilder(target, InsecureChannelCredentials.create()).build();
             Assignment2Grpc.Assignment2BlockingStub stub = Assignment2Grpc.newBlockingStub(channel);

            try {
                Assignment2OuterClass.ZombieApocalypseRequest.Builder apiRequest = Assignment2OuterClass.ZombieApocalypseRequest.newBuilder()
                        .setAuth(authString)
                        .setName(request.getName())
                        .setStrength(request.getStrength());

                for (Client2ServerOuterClass.ZombieApocalypseAbility current : request.getAbilitiesList()){
                    apiRequest.addAbilitiesValue(current.getNumber());
                }

                Assignment2OuterClass.ZombieApocalypseResponse apiCall= stub.zombieApocalypse(apiRequest.build());

                Client2ServerOuterClass.CreateCharacterResponse response = Client2ServerOuterClass.CreateCharacterResponse.newBuilder()
                        .setPointsTotal(apiCall.getPointsTotal())
                        .setEvaluation(apiCall.getEvaluation())
                        .build();

                responseObserver.onNext(response);
                responseObserver.onCompleted();
            } catch (StatusRuntimeException e) {
                System.err.println("RPC failed: " + e.getStatus());
                e.printStackTrace();
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                channel.shutdown();
            }

        }

        public void learnAbility(Client2ServerOuterClass.LearnAbilityRequest request, StreamObserver<Client2ServerOuterClass.LearnAbilityResponse> responseObserver){
            ManagedChannel channel = Grpc.newChannelBuilder(target, InsecureChannelCredentials.create()).build();
            Assignment2Grpc.Assignment2BlockingStub stub = Assignment2Grpc.newBlockingStub(channel);
            try {
                Client2ServerOuterClass.LearnAbilityResponse.Builder response = Client2ServerOuterClass.LearnAbilityResponse.newBuilder().setNewAbilityLearned(false);

                Assignment2OuterClass.ZombieApocalypseRequest.Builder apiRequest = Assignment2OuterClass.ZombieApocalypseRequest.newBuilder()
                        .setAuth(authString)
                        .setStrength(request.getStrength());

                for (Client2ServerOuterClass.ZombieApocalypseAbility current : request.getCurrentAbilitiesList()){
                    apiRequest.addAbilitiesValue(current.getNumber());
                    response.addAbility(current);
                }


                if (request.getNewAbility()== Client2ServerOuterClass.ZombieApocalypseAbility.IMPERSONATE_ZOMBIES && request.getStrength()>=3){
                    response.setNewAbilityLearned(true);
                    response.addAbility(Client2ServerOuterClass.ZombieApocalypseAbility.IMPERSONATE_ZOMBIES);
                    apiRequest.addAbilitiesValue(Client2ServerOuterClass.ZombieApocalypseAbility.IMPERSONATE_ZOMBIES_VALUE);
                }else if (request.getNewAbility()== Client2ServerOuterClass.ZombieApocalypseAbility.FAST_RUNNER && request.getStrength()>=5){
                    response.setNewAbilityLearned(true);
                    apiRequest.addAbilitiesValue(Client2ServerOuterClass.ZombieApocalypseAbility.FAST_RUNNER_VALUE);
                    response.addAbility(Client2ServerOuterClass.ZombieApocalypseAbility.FAST_RUNNER);
                }else if (request.getNewAbility()== Client2ServerOuterClass.ZombieApocalypseAbility.IMMUNE_TO_BITES && request.getStrength()>=7){
                    response.setNewAbilityLearned(true);
                    apiRequest.addAbilitiesValue(Client2ServerOuterClass.ZombieApocalypseAbility.IMMUNE_TO_BITES_VALUE);
                    response.addAbility(Client2ServerOuterClass.ZombieApocalypseAbility.IMMUNE_TO_BITES);
                }else if (request.getNewAbility()== Client2ServerOuterClass.ZombieApocalypseAbility.AWESOME_ZOMBIE_DANCE_MOVES && request.getStrength()==10){
                    response.setNewAbilityLearned(true);
                    apiRequest.addAbilitiesValue(Client2ServerOuterClass.ZombieApocalypseAbility.AWESOME_ZOMBIE_DANCE_MOVES_VALUE);
                    response.addAbility(Client2ServerOuterClass.ZombieApocalypseAbility.AWESOME_ZOMBIE_DANCE_MOVES);
                }

                Assignment2OuterClass.ZombieApocalypseResponse apiResponse = stub.zombieApocalypse(apiRequest.build());

                response.setPointsTotal(apiResponse.getPointsTotal());
                response.setProbabilityToSurviveOneYear(apiResponse.getProbabilityToSurviveOneYear());
                response.setProbabilityToSurviveTwoYears(apiResponse.getProbabilityToSurviveTwoYears());

                responseObserver.onNext(response.build());
                responseObserver.onCompleted();
            } catch (StatusRuntimeException e) {
                System.err.println("RPC failed: " + e.getStatus());
                e.printStackTrace();
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                channel.shutdown();
            }
        }

        public void strengthVerbessern(Client2ServerOuterClass.StrengthVerbessernRequest request, StreamObserver<Client2ServerOuterClass.StrengthVerbessernResponse> responseObserver){
            ManagedChannel channel = Grpc.newChannelBuilder(target, InsecureChannelCredentials.create()).build();
            Assignment2Grpc.Assignment2BlockingStub stub = Assignment2Grpc.newBlockingStub(channel);
            try {

                if (request.getCurrentStrength()==10){
                    Client2ServerOuterClass.StrengthVerbessernResponse response = Client2ServerOuterClass.StrengthVerbessernResponse.newBuilder().build();
                    responseObserver.onNext(response);
                    return;
                }
                Client2ServerOuterClass.StrengthVerbessernResponse.Builder response = Client2ServerOuterClass.StrengthVerbessernResponse.newBuilder();
                Assignment2OuterClass.ZombieApocalypseRequest.Builder apiRequest = Assignment2OuterClass.ZombieApocalypseRequest.newBuilder().setAuth(authString);


                for (Client2ServerOuterClass.ZombieApocalypseAbility current : request.getCurrentAbilitiesList()){
                    apiRequest.addAbilitiesValue(current.getNumber());
                }
                apiRequest.setStrength(request.getCurrentStrength()+1);
                Assignment2OuterClass.ZombieApocalypseResponse apiResponse = stub.zombieApocalypse(apiRequest.build());


                if (apiResponse.getProbabilityToSurviveOneYear()<70 && request.getCurrentAbilitiesValueList().size()<2){
                    response.addRecommendation("Du bist zu Schwach für das erste Jahr und hast erst eine Fähigkeit. " +
                            "Versuche eine neue Fähigkeiten zu erlernen!\n");
                }

                if (apiResponse.getProbabilityToSurviveTwoYears()<60){
                    response.addRecommendation("Du musst sowohl stärker werden, als auch neue Fähigkeiten erlernen!\n");
                }

                System.out.println(apiResponse.getProbabilityToSurviveOneYear());

                response.setNewStrength(request.getCurrentStrength()+1)
                        .setPointsTotal(apiResponse.getPointsTotal())
                        .setProbabilityToSurviveOneYear(apiResponse.getProbabilityToSurviveOneYear())
                        .setProbabilityToSurviveTwoYears(apiResponse.getProbabilityToSurviveTwoYears())
                        .build();

                responseObserver.onNext(response.build());
                responseObserver.onCompleted();
            } catch (StatusRuntimeException e) {
                System.err.println("RPC failed: " + e.getStatus());
                e.printStackTrace();
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                channel.shutdown();
            }
            }


    }


}
