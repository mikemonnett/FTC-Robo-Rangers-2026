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
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.pedro.Constants;

@Autonomous(name = "PedroAutonSafe", group = "Autonomous")
public class PedroAutonSafe extends LinearOpMode {


    private Follower follower;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(56, 8, 270);
    private final Pose path1 = poseFactory.of(7.9599, 7.6127, 270);
    private final Pose path1Control1 = poseFactory.of(25.7086, 48.2872, 0);
    private final Pose point2Start = poseFactory.of(7.9599, 7.6127, 270);
    private final Pose point2 = poseFactory.of(55.6424, 8.43, 270);
    private final Pose point2Control1 = poseFactory.of(29.6102, 29.8369, 0);
    private final Pose point3Start = poseFactory.of(55.6424, 8.43, 270);
    private final Pose point3 = poseFactory.of(10.4822, 101.956, 270);
    private final Pose point3Control1 = poseFactory.of(12.4548, 29.3588, 0);

    private DcMotorEx launcher = null;
    private DcMotor intake = null;
    private DcMotorEx windmillMotor = null;
    public int LAUNCHER_TARGET_VELOCITY = 1200;
    private ElapsedTime runtime = new ElapsedTime();

    // Autonomous routine
    public Command autoRoutine() {
        return sequential(
                shootCommand(), //1st shooting
                follow(follower, path1()), //to garden
                intakeCommand(), //take in pollen
                follow(follower, path2()), //back to main shoot position
                shootCommand(), //2nd shooting
                follow(follower, path3())  //park
        );
    }



    @Override
    public void runOpMode() {
        Scheduler.reset();

        intake = hardwareMap.get(DcMotor.class, "intake");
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
        return Paths.curve(point2Start, point2Control1, point2).linear(point2Start, point2);
    }

    public Path path3() {
        return Paths.curve(point3Start, point3Control1, point3).linear(point3Start, point3);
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
                waitMs(5000), // shoot 5 secs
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
                }),
                waitMs(3000), //intake 3 secs
                instant(() -> {
                    // Turn off
                    intake.setPower(0);
                })
        );
    }

}


