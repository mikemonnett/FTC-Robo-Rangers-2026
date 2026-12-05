package org.firstinspires.ftc.teamcode;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.pedro.Constants;

@Autonomous(name = "PedroAutonBetterPlus", group = "Autonomous")
public class PedroAutonBetterPlus extends LinearOpMode {


    private Follower follower;

    private final PoseFactory poseFactory = PoseFactory.degrees();



    private final Pose start = poseFactory.of(56, 8, 270);
    private final Pose path1 = poseFactory.of(7.9599, 7.3943, 270);
    private final Pose path1Control1 = poseFactory.of(25.7086, 48.2872, 0);
    private final Pose point2Start = poseFactory.of(7.9599, 7.3943, 270);
    private final Pose point2 = poseFactory.of(60.5619, 124.1318, 90);
    private final Pose point2Control1 = poseFactory.of(109.285, 39.649, 0);
    private final Pose point2Control2 = poseFactory.of(43.8798, 51.4363, 0);
    private final Pose point2Control3 = poseFactory.of(72.2786, 85.106, 0);
    private final Pose point2Control4 = poseFactory.of(65.6966, 115.9202, 0);
    private final Pose point3Start = poseFactory.of(60.5619, 124.1318, 90);
    private final Pose point3 = poseFactory.of(46.7026, 126.8317, 90);
    private final Pose point3Control1 = poseFactory.of(53.0645, 121.0201, 0);
    private final Pose point4Start = poseFactory.of(46.7026, 126.8317, 90);
    private final Pose point4 = poseFactory.of(60.398, 125.4544, 90);
    private final Pose point4Control1 = poseFactory.of(51.5908, 118.8329, 0);
    private final Pose point5Start = poseFactory.of(60.398, 125.4544, 90);
    private final Pose point5 = poseFactory.of(10.1382, 115.6329, 90);
    private final Pose point5Control1 = poseFactory.of(47.4953, 109.6672, 0);


    private DcMotorEx launcher = null;
    private DcMotor intake = null;
    private CRServo leftIntakeServo = null;
    private CRServo rightIntakeServo = null;
    private DcMotorEx windmillMotor = null;
    public int LAUNCHER_TARGET_VELOCITY = 1200;
    private ElapsedTime runtime = new ElapsedTime();

    // Autonomous routine
    public Command autoRoutine() {
        return sequential(
                shootCommand(), //1st shooting
                follow(follower, path1()), //to garden
                intakeCommand(), //take in pollen
                follow(follower, path2()), //to 2nd shoot position
                shootCommand(), //2nd shooting
                follow(follower, path3()), //to flower
                intakeCommand(), //take in pollen
                follow(follower, path4()), //back to shoot position
                shootCommand(), //3rd shooting
                follow(follower, path5()) //park
        );
    }



    @Override
    public void runOpMode() {
        Scheduler.reset();

        intake = hardwareMap.get(DcMotor.class, "intake");
        leftIntakeServo = hardwareMap.get(CRServo.class, "left_intake_servo");
        rightIntakeServo = hardwareMap.get(CRServo.class, "right_intake_servo");
        launcher = hardwareMap.get(DcMotorEx.class, "launcher");
        windmillMotor = hardwareMap.get(DcMotorEx.class, "windmillMotor");

        launcher.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        launcher.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(200, 0, 0, 12.5));


        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();

        waitForStart();

        schedule(autoRoutine());
        while (opModeIsActive()) {
            follower.update();
            Scheduler.execute();
        }

    }

    public Path path1() {
        return Paths.curve(start, path1Control1, path1).linear(start, path1);
    }

    public Path path2() {
        return Paths.curve(point2Start, point2Control1, point2Control2, point2Control3, point2).linear(point2Start, point2);
    }

    public Path path3() {
        return Paths.curve(point3Start, point3Control1, point3).linear(point3Start, point3);
    }

    public Path path4() {
        return Paths.curve(point4Start, point4Control1, point4).linear(point4Start, point4);
    }

    public Path path5() {
        return Paths.line(point5Start, point5).linear(point5Start, point5);
    }
    private Command shootCommand() {
        return sequential(
                instant(() -> {
                    telemetry.addData("Status", "Spinning up flywheel 3 seconds...");
                    telemetry.update();
                    launcher.setVelocity(LAUNCHER_TARGET_VELOCITY);
                }),
                waitMs(3000), //spin up 3 secs
                instant(() -> {
                    //bring pollen
                    telemetry.addData("Status", "Shooting 5 seconds...");
                    telemetry.update();
                    windmillMotor.setPower(1.0);
                }),
                waitMs(3000), // shoot 5 secs
                instant(() -> {
                    // Turn off shooter / reset servo here
                    launcher.setPower(0);
                    windmillMotor.setPower(0);
                    intake.setPower(0);
                })
        );
    }

    private Command intakeCommand() {
        return sequential(
                instant(() -> {
                    telemetry.addData("Status", "Take in pollen 3 seconds...");
                    telemetry.update();
                    intake.setPower(1.0);
                    leftIntakeServo.setPower(-1.0);
                    rightIntakeServo.setPower(-1.0);
                }),
                waitMs(3000), //intake 3 secs
                instant(() -> {
                    // Turn off
                    intake.setPower(0);
                    leftIntakeServo.setPower(0);
                    rightIntakeServo.setPower(0);
                })
        );
    }

}


